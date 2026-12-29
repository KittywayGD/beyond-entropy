#!/usr/bin/env python3
"""
Télécharge automatiquement tous les mods Modrinth (et leurs dépendances requises récursivement)
listés dans pack/manifest/modlist.json directement dans une instance PrismLauncher,
puis synchronise Entropic Research, KubeJS et FTB Quests.

Usage :
  ./pack/scripts/download-mods.py /chemin/vers/instance/minecraft
  ./pack/scripts/download-mods.py --wave1 /chemin/vers/instance/minecraft
  ./pack/scripts/download-mods.py          # auto-détecte ~/.local/share/PrismLauncher/instances/Beyond Entropy/minecraft
"""
import argparse
import hashlib
import json
import os
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

API_BASE = "https://api.modrinth.com/v2"
USER_AGENT = "BeyondEntropyModpack/0.4.1 (https://github.com/KittywayGD/beyond-entropy)"

WAVE1_IDS = {
    "entropic_research", "kubejs", "ftbquests", "ftbultimine", "emi", "jade",
    "functionalstorage", "sophisticatedstorage", "sophisticatedbackpacks",
    "pipez", "spark", "ferritecore", "modernfix",
}


def api_get(path: str):
    url = f"{API_BASE}{path}"
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode("utf-8"))


def sha512_file(path: Path) -> str:
    h = hashlib.sha512()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def download_file(url: str, dest: Path, expected_sha512: str | None = None):
    if dest.exists() and expected_sha512:
        if sha512_file(dest) == expected_sha512:
            print(f"  [OK] Déjà présent : {dest.name}")
            return
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    tmp = dest.with_suffix(dest.suffix + ".part")
    with urllib.request.urlopen(req, timeout=60) as resp, open(tmp, "wb") as out:
        while True:
            chunk = resp.read(65536)
            if not chunk:
                break
            out.write(chunk)
    if expected_sha512 and sha512_file(tmp) != expected_sha512:
        tmp.unlink(missing_ok=True)
        raise RuntimeError(f"Checksum mismatch for {dest.name}")
    tmp.replace(dest)
    print(f"  [DL] Téléchargé : {dest.name}")


def pick_best_version(versions: list[dict]) -> dict | None:
    if not versions:
        return None
    for vtype in ("release", "beta", "alpha"):
        for v in versions:
            if v.get("version_type") == vtype:
                return v
    return versions[0]


def fetch_modrinth_recursive(
    project_id_or_slug: str,
    mc_version: str,
    loader: str,
    mods_dir: Path,
    visited: set[str],
    failed: list[tuple[str, str]],
):
    if project_id_or_slug in visited:
        return

    loaders_q = urllib.parse.quote(json.dumps([loader]))
    versions_q = urllib.parse.quote(json.dumps([mc_version]))
    try:
        project = api_get(f"/project/{urllib.parse.quote(project_id_or_slug)}")
        canonical_id = project["id"]
        slug = project["slug"]
        if canonical_id in visited or slug in visited:
            return
        visited.add(canonical_id)
        visited.add(slug)
        visited.add(project_id_or_slug)

        versions = api_get(
            f"/project/{canonical_id}/version?loaders={loaders_q}&game_versions={versions_q}"
        )
    except urllib.error.HTTPError as e:
        failed.append((project_id_or_slug, f"HTTP {e.code}"))
        return
    except Exception as e:
        failed.append((project_id_or_slug, str(e)))
        return

    best = pick_best_version(versions)
    if not best:
        failed.append((slug, f"Aucune version {mc_version}/{loader} sur Modrinth"))
        return

    files = best.get("files", [])
    primary = next((f for f in files if f.get("primary")), files[0] if files else None)
    if not primary:
        failed.append((slug, "Aucun fichier jar trouvé"))
        return

    print(f"• {project.get('title', slug)} ({best.get('version_number')})")
    download_file(
        primary["url"],
        mods_dir / primary["filename"],
        primary.get("hashes", {}).get("sha512"),
    )

    for dep in best.get("dependencies", []):
        if dep.get("dependency_type") != "required":
            continue
        dep_pid = dep.get("project_id")
        if dep_pid and dep_pid not in visited:
            fetch_modrinth_recursive(dep_pid, mc_version, loader, mods_dir, visited, failed)


def main():
    parser = argparse.ArgumentParser(description="Télécharge les mods Modrinth du manifeste Beyond Entropy dans PrismLauncher.")
    parser.add_argument(
        "instance_dir",
        nargs="?",
        default=str(Path.home() / ".local/share/PrismLauncher/instances/Beyond Entropy/minecraft"),
        help="Dossier minecraft/ de l'instance PrismLauncher",
    )
    parser.add_argument("--wave1", action="store_true", help="Télécharger uniquement le noyau T0 (Vague 1)")
    parser.add_argument("--no-sync", action="store_true", help="Ne pas lancer sync-mod.sh après le téléchargement")
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parents[2]
    manifest_path = repo_root / "pack/manifest/modlist.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))

    mc_version = manifest["minecraft"]
    loader = manifest["loader"]
    instance_dir = Path(args.instance_dir).expanduser()
    mods_dir = instance_dir / "mods"
    mods_dir.mkdir(parents=True, exist_ok=True)

    print(f"Instance cible : {instance_dir}")
    print(f"Cible          : Minecraft {mc_version} / {loader}")
    print(f"Mode           : {'Vague 1 (Noyau T0)' if args.wave1 else 'Complet (v1)'}\n")

    visited: set[str] = set()
    failed: list[tuple[str, str]] = []
    curseforge_manual: list[dict] = []

    for mod in manifest["mods"]:
        if args.wave1 and mod["id"] not in WAVE1_IDS:
            continue
        if mod.get("status") == "local":
            continue

        platform = mod.get("platform")
        slug = mod.get("slug")
        if platform == "modrinth" and slug:
            fetch_modrinth_recursive(slug, mc_version, loader, mods_dir, visited, failed)
        elif platform == "curseforge":
            # Certains mods listés CurseForge ont aussi un miroir Modrinth : on tente d'abord !
            before_fail = len(failed)
            fetch_modrinth_recursive(slug, mc_version, loader, mods_dir, visited, failed)
            if len(failed) > before_fail:
                failed.pop()  # Pas un vrai échec, juste CurseForge-only
                curseforge_manual.append(mod)

    print("\n" + "=" * 60)
    if failed:
        print("Mods Modrinth non résolus automatiquement :")
        for slug, reason in failed:
            print(f"  - {slug} : {reason}")
        print()

    if curseforge_manual:
        print("Mods CurseForge-only (à cocher en 1 clic dans PrismLauncher -> Télécharger des mods -> CurseForge) :")
        for m in curseforge_manual:
            print(f"  - {m['name']}  (https://www.curseforge.com/minecraft/mc-mods/{m['slug']})")
        print()

    if not args.no_sync:
        sync_script = repo_root / "pack/scripts/sync-mod.sh"
        print("Lancement de sync-mod.sh...")
        subprocess.run([str(sync_script), str(instance_dir)], check=True)


if __name__ == "__main__":
    main()
