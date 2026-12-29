#!/usr/bin/env python3
"""
Publication automatisée sur CurseForge via l'API officielle Upload v1
(https://minecraft.curseforge.com/api/projects/{projectId}/upload-file).

Fonctionnalités (0 dépendance externe, Python 3.10+ stdlib uniquement) :
  - Résout dynamiquement les IDs `gameVersions` CurseForge pour Minecraft (ex. 1.21.1) et NeoForge
  - Extrait automatiquement le changelog de la version courante depuis CHANGELOG.md
  - Uploade un fichier principal (.jar mod ou .zip modpack) ou un fichier additionnel (`--parent-file-id`, ex. Server Pack)
  - Retourne le nouveau `fileID` (et l'écrit dans `$GITHUB_OUTPUT` si `--github-output-key` est fourni)
  - Peut attendre automatiquement l'approbation CurseForge d'un fichier fraîchement uploadé (`--wait-approved`)

Usage :
  # Uploader Entropic Research :
  CURSEFORGE_UPLOAD_TOKEN=... python3 pack/scripts/publish-curseforge.py \
      --project-id 1910394 \
      --file mod/build/libs/entropic_research-0.3.0.jar \
      --display-name "Entropic Research 0.3.0 (NeoForge 1.21.1)" \
      --mc-version 1.21.1 --loader NeoForge \
      --optional-dep emi --optional-dep jade

  # Uploader le Modpack + attacher son Server Pack :
  CURSEFORGE_UPLOAD_TOKEN=... python3 pack/scripts/publish-curseforge.py \
      --project-id <MODPACK_ID> \
      --file dist/Beyond-Entropy-0.3.0-curseforge.zip \
      --display-name "Beyond Entropy v0.3.0" \
      --mc-version 1.21.1 --loader NeoForge \
      --server-pack dist/Beyond-Entropy-0.3.0-server.zip \
      --server-display-name "Beyond Entropy v0.3.0 — Server Pack"
"""
from __future__ import annotations

import argparse
import json
import mimetypes
import os
import re
import sys
import time
import urllib.error
import urllib.request
import uuid
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
CF_UPLOAD_BASE = "https://minecraft.curseforge.com/api"
CF_CORE_BASE = "https://api.curseforge.com/v1"
CFWIDGET_BASE = "https://api.cfwidget.com"
USER_AGENT = "BeyondEntropyPublisher/1.0 (https://github.com/KittywayGD/beyond-entropy)"


def cf_get_json(url: str, token: str | None = None, header_name: str = "X-Api-Token") -> object:
    headers = {"User-Agent": USER_AGENT, "Accept": "application/json"}
    if token:
        headers[header_name] = token
    req = urllib.request.Request(url, headers=headers, method="GET")
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def resolve_game_version_ids(
    token: str,
    mc_version: str,
    loader: str | None,
    java_version: str | None = None,
    include_sides: bool = False,
) -> list[int]:
    """Résout les IDs numériques CurseForge pour MC + Modloader (+ Java/Sides optionnels)."""
    version_types = cf_get_json(f"{CF_UPLOAD_BASE}/game/version-types", token=token)
    versions = cf_get_json(f"{CF_UPLOAD_BASE}/game/versions", token=token)

    type_by_id = {int(t["id"]): str(t.get("slug", "")).lower() for t in version_types}
    mc_major_minor = ".".join(mc_version.split(".")[:2])  # ex. 1.21
    mc_type_slug = f"minecraft-{mc_major_minor.replace('.', '-')}"

    ids: list[int] = []

    # 1. Version Minecraft exacte
    mc_match = next(
        (
            int(v["id"])
            for v in versions
            if str(v.get("name", "")).strip() == mc_version
            and type_by_id.get(int(v["gameVersionTypeID"]), "").startswith("minecraft-")
        ),
        None,
    )
    if mc_match is None:
        raise RuntimeError(f"Version Minecraft '{mc_version}' introuvable dans l'API CurseForge (type attendu: {mc_type_slug})")
    ids.append(mc_match)

    # 2. Modloader (ex. NeoForge)
    if loader:
        loader_lower = loader.strip().lower()
        loader_match = next(
            (
                int(v["id"])
                for v in versions
                if str(v.get("name", "")).strip().lower() == loader_lower
                and type_by_id.get(int(v["gameVersionTypeID"]), "") == "modloader"
            ),
            None,
        )
        if loader_match is None:
            raise RuntimeError(f"Modloader '{loader}' introuvable dans l'API CurseForge")
        ids.append(loader_match)

    # 3. Java (optionnel, ex. "Java 21")
    if java_version:
        java_lower = java_version.strip().lower()
        java_match = next(
            (
                int(v["id"])
                for v in versions
                if str(v.get("name", "")).strip().lower() == java_lower
                and type_by_id.get(int(v["gameVersionTypeID"]), "") == "java"
            ),
            None,
        )
        if java_match is not None:
            ids.append(java_match)

    # 4. Environnements Client + Server (optionnel)
    if include_sides:
        for side_name in ("client", "server"):
            side_match = next(
                (
                    int(v["id"])
                    for v in versions
                    if str(v.get("name", "")).strip().lower() == side_name
                    and type_by_id.get(int(v["gameVersionTypeID"]), "") == "environment"
                ),
                None,
            )
            if side_match is not None:
                ids.append(side_match)

    return sorted(set(ids))


def extract_changelog(changelog_path: Path, version: str) -> str:
    """Extrait la section `## [<version>]` de CHANGELOG.md (ou fallback propre)."""
    if not changelog_path.exists():
        return f"Release v{version}"
    text = changelog_path.read_text(encoding="utf-8")
    pattern = re.compile(
        rf"^##\s+\[{re.escape(version)}\][^\n]*\n(.*?)(?=^##\s+\[|\Z)",
        re.MULTILINE | re.DOTALL,
    )
    match = pattern.search(text)
    if match:
        body = match.group(1).strip()
        if body:
            return body
    return f"Release v{version} — see CHANGELOG.md on GitHub for full details."


def build_multipart_body(metadata_json: str, file_path: Path) -> tuple[bytes, str]:
    boundary = f"----BeyondEntropyCF{uuid.uuid4().hex}"
    crlf = b"\r\n"
    parts: list[bytes] = []

    # Champ metadata (JSON)
    parts.append(f"--{boundary}".encode("ascii"))
    parts.append(b'Content-Disposition: form-data; name="metadata"')
    parts.append(b"Content-Type: application/json; charset=utf-8")
    parts.append(b"")
    parts.append(metadata_json.encode("utf-8"))

    # Champ file (binaire)
    mime_type = mimetypes.guess_type(file_path.name)[0] or "application/octet-stream"
    parts.append(f"--{boundary}".encode("ascii"))
    parts.append(
        f'Content-Disposition: form-data; name="file"; filename="{file_path.name}"'.encode("utf-8")
    )
    parts.append(f"Content-Type: {mime_type}".encode("ascii"))
    parts.append(b"")
    parts.append(file_path.read_bytes())

    parts.append(f"--{boundary}--".encode("ascii"))
    parts.append(b"")

    body = crlf.join(parts)
    content_type = f"multipart/form-data; boundary={boundary}"
    return body, content_type


def upload_file(
    project_id: int,
    file_path: Path,
    metadata: dict,
    token: str,
    dry_run: bool = False,
) -> int:
    metadata_str = json.dumps(metadata, ensure_ascii=False)
    print(f"[CF] Upload -> projectID={project_id}, file={file_path.name} ({file_path.stat().st_size} bytes)")
    print(f"[CF] Metadata: {json.dumps({k: ('<changelog>' if k == 'changelog' else v) for k, v in metadata.items()}, ensure_ascii=False)}")

    if dry_run:
        print("[CF] DRY-RUN actif : aucun envoi effectué (retourne fileID fictif 0)")
        return 0

    body, content_type = build_multipart_body(metadata_str, file_path)
    url = f"{CF_UPLOAD_BASE}/projects/{project_id}/upload-file"
    req = urllib.request.Request(
        url,
        data=body,
        headers={
            "User-Agent": USER_AGENT,
            "X-Api-Token": token,
            "Content-Type": content_type,
            "Content-Length": str(len(body)),
        },
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=180) as resp:
            payload = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        err_body = exc.read().decode("utf-8", errors="replace")
        raise RuntimeError(
            f"Échec upload CurseForge (HTTP {exc.code}) pour projectID={project_id} ({file_path.name}) : {err_body}"
        ) from exc

    file_id = int(payload["id"])
    print(f"[OK] Uploadé sur CurseForge : projectID={project_id}, fileID={file_id}")
    return file_id


def wait_for_file_approval(
    project_id: int,
    file_id: int,
    timeout_seconds: int = 600,
    poll_interval: int = 15,
    cf_core_api_key: str | None = None,
) -> bool:
    """Attend que le scanner automatique CurseForge approuve un fichier fraîchement uploadé."""
    if file_id <= 0:
        return True
    deadline = time.monotonic() + timeout_seconds
    attempt = 0
    print(f"[CF] Attente approbation CurseForge pour projectID={project_id}, fileID={file_id} (max {timeout_seconds}s)...")
    while time.monotonic() < deadline:
        attempt += 1
        try:
            if cf_core_api_key:
                data = cf_get_json(
                    f"{CF_CORE_BASE}/mods/{project_id}/files/{file_id}",
                    token=cf_core_api_key,
                    header_name="x-api-key",
                )
                file_obj = data.get("data", {}) if isinstance(data, dict) else {}
                # CurseForge Core API FileStatus:
                # 1=Processing, 2=ChangesRequired, 3=UnderReview, 4=Approved, 5=Rejected,
                # 6=MalwareDetected, 7=Deleted, 8=Archived, 9=Testing, 10=Released, 11=ReadyForReview,
                # 12=Deprecated, 13=Baking, 14=AwaitingPublishing, 15=FailedPublishing
                status = int(file_obj.get("fileStatus", 0))
                if status in (4, 10):
                    print(f"[OK] Fichier {file_id} approuvé (fileStatus={status}, tentative {attempt}) !", flush=True)
                    return True
                if status in (5, 6, 7, 15):
                    raise RuntimeError(f"Fichier {file_id} rejeté/bloqué par CurseForge (fileStatus={status})")
                print(f"  [wait #{attempt}] fileStatus={status}, nouvel essai dans {poll_interval}s...", flush=True)
            else:
                data = cf_get_json(f"{CFWIDGET_BASE}/{project_id}")
                files = data.get("files", []) if isinstance(data, dict) else []
                if any(int(f.get("id", 0)) == file_id for f in files):
                    print(f"[OK] Fichier {file_id} visible/approuvé via CFWidget (tentative {attempt}) !", flush=True)
                    return True
                print(f"  [wait #{attempt}] pas encore visible sur CFWidget, nouvel essai dans {poll_interval}s...", flush=True)
        except urllib.error.HTTPError as exc:
            print(f"  [wait #{attempt}] HTTP {exc.code}, nouvel essai dans {poll_interval}s...", flush=True)
        except urllib.error.URLError as exc:
            print(f"  [wait #{attempt}] erreur réseau ({exc.reason}), nouvel essai dans {poll_interval}s...", flush=True)
        time.sleep(poll_interval)
    print(f"[WARN] Délai d'attente dépassé ({timeout_seconds}s) pour fileID={file_id} ; poursuite malgré tout.", flush=True)
    return False


def write_github_output(key: str, value: str) -> None:
    gh_out = os.environ.get("GITHUB_OUTPUT")
    if gh_out and key:
        with open(gh_out, "a", encoding="utf-8") as fh:
            fh.write(f"{key}={value}\n")


def main() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(line_buffering=True)
    if hasattr(sys.stderr, "reconfigure"):
        sys.stderr.reconfigure(line_buffering=True)
    parser = argparse.ArgumentParser(
        description="Publie un mod, modpack ou server pack sur CurseForge via l'API officielle."
    )
    parser.add_argument("--project-id", type=int, required=True, help="CurseForge Project ID cible")
    parser.add_argument("--file", required=True, help="Chemin du fichier .jar ou .zip à uploader")
    parser.add_argument("--display-name", required=True, help="Nom affiché sur CurseForge")
    parser.add_argument("--release-type", choices=("release", "beta", "alpha"), default="release")
    parser.add_argument("--mc-version", default="1.21.1", help="Version Minecraft (défaut: 1.21.1)")
    parser.add_argument("--loader", default="NeoForge", help="Modloader CurseForge (défaut: NeoForge)")
    parser.add_argument("--java-version", default="", help="Tag Java optionnel (ex. 'Java 21')")
    parser.add_argument("--include-sides", action="store_true", help="Ajouter les tags Client & Server")
    parser.add_argument("--changelog-text", help="Texte Markdown du changelog")
    parser.add_argument("--changelog-file", help="Fichier Markdown à lire comme changelog")
    parser.add_argument("--changelog-version", help="Version à extraire automatiquement depuis CHANGELOG.md")
    parser.add_argument("--required-dep", action="append", default=[], help="Slug CurseForge de dépendance requise")
    parser.add_argument("--optional-dep", action="append", default=[], help="Slug CurseForge de dépendance optionnelle")
    parser.add_argument("--parent-file-id", type=int, help="File ID parent pour uploader un fichier additionnel (ex. Server Pack)")
    parser.add_argument("--server-pack", help="Chemin optionnel d'un Server Pack .zip à attacher automatiquement après l'upload principal")
    parser.add_argument("--server-display-name", help="Nom affiché pour le Server Pack additionnel")
    parser.add_argument("--wait-approved", action="store_true", help="Attendre que CurseForge approuve le fichier avant de continuer")
    parser.add_argument("--wait-timeout", type=int, default=420, help="Timeout max en secondes pour --wait-approved (défaut: 420)")
    parser.add_argument("--github-output-key", help="Nom de la variable à écrire dans $GITHUB_OUTPUT (fileID)")
    parser.add_argument("--dry-run", action="store_true", help="Valider les métadonnées sans envoyer de fichier")
    args = parser.parse_args()

    token = os.environ.get("CURSEFORGE_UPLOAD_TOKEN", "").strip()
    if not token and not args.dry_run:
        print(
            "Erreur : variable d'environnement CURSEFORGE_UPLOAD_TOKEN manquante. "
            "Crée un token sur https://legacy.curseforge.com/account/api-tokens et ajoute-le aux secrets GitHub.",
            file=sys.stderr,
        )
        return 1

    file_path = Path(args.file).expanduser().resolve()
    if not file_path.is_file():
        print(f"Erreur : fichier introuvable : {file_path}", file=sys.stderr)
        return 1

    if args.changelog_text:
        changelog = args.changelog_text
    elif args.changelog_file:
        changelog = Path(args.changelog_file).read_text(encoding="utf-8").strip()
    elif args.changelog_version:
        changelog = extract_changelog(REPO_ROOT / "CHANGELOG.md", args.changelog_version)
    else:
        ver = (REPO_ROOT / "VERSION").read_text(encoding="utf-8").strip()
        changelog = extract_changelog(REPO_ROOT / "CHANGELOG.md", ver)

    metadata: dict = {
        "changelog": changelog,
        "changelogType": "markdown",
        "displayName": args.display_name,
        "releaseType": args.release_type,
    }

    if args.parent_file_id:
        metadata["parentFileID"] = args.parent_file_id
    else:
        if args.dry_run and not token:
            metadata["gameVersions"] = ["<resolved-at-runtime>"]
        else:
            metadata["gameVersions"] = resolve_game_version_ids(
                token=token,
                mc_version=args.mc_version,
                loader=args.loader or None,
                java_version=args.java_version or None,
                include_sides=args.include_sides,
            )

    projects_rel: list[dict] = []
    for slug in args.required_dep:
        projects_rel.append({"slug": slug, "type": "requiredDependency"})
    for slug in args.optional_dep:
        projects_rel.append({"slug": slug, "type": "optionalDependency"})
    if projects_rel:
        metadata["relations"] = {"projects": projects_rel}

    file_id = upload_file(args.project_id, file_path, metadata, token, dry_run=args.dry_run)

    if args.github_output_key:
        write_github_output(args.github_output_key, str(file_id))

    if args.wait_approved and not args.dry_run:
        wait_for_file_approval(
            project_id=args.project_id,
            file_id=file_id,
            timeout_seconds=args.wait_timeout,
            cf_core_api_key=os.environ.get("CURSEFORGE_API_KEY"),
        )

    if args.server_pack:
        srv_path = Path(args.server_pack).expanduser().resolve()
        if not srv_path.is_file():
            print(f"Erreur : Server Pack introuvable : {srv_path}", file=sys.stderr)
            return 1
        srv_meta = {
            "changelog": changelog,
            "changelogType": "markdown",
            "displayName": args.server_display_name or srv_path.name,
            "parentFileID": file_id,
            "releaseType": args.release_type,
        }
        srv_id = upload_file(args.project_id, srv_path, srv_meta, token, dry_run=args.dry_run)
        if args.github_output_key:
            write_github_output(f"{args.github_output_key}_server", str(srv_id))

    return 0


if __name__ == "__main__":
    sys.exit(main())
