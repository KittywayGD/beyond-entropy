#!/usr/bin/env python3
"""
Export universel du modpack Beyond Entropy (Client .mrpack + Pack Serveur Dédié .zip).

Formats produits dans dist/ (ou --output-dir) :
  1. Beyond-Entropy-<version>.mrpack
     Format ouvert Modrinth v1 importable directement dans PrismLauncher, Modrinth App,
     ATLauncher, MultiMC, GDLauncher (Windows / Linux / macOS · x86_64 & ARM64).
  2. Beyond-Entropy-<version>-server.zip
     Pack serveur dédié multi-OS prêt à l'emploi :
       - mods maison (Entropic Research + RustOpt universel 6 plateformes)
       - config/, defaultconfigs/, kubejs/
       - server.properties préconfiguré (level-type=entropic_research\\:skyblock)
       - user_jvm_args.txt (G1GC optimisé 6-8 Go)
       - start.sh (Linux/macOS) + start.bat (Windows) + install-server-mods.py
  3. Beyond-Entropy-<version>-export-report.md
     Inventaire complet des mods Modrinth verrouillés (SHA-512) et liste des mods
     CurseForge-only à compléter (ou à inclure en privé via --curseforge-dir).

Usage :
  # Export standard en résolvant les dernières versions compatibles sur Modrinth :
  python3 pack/scripts/export-pack.py

  # Verrouiller les versions exactes dans pack/manifest/modlock.json puis exporter :
  python3 pack/scripts/export-pack.py --lock

  # Export 100 % hors-ligne / reproductible depuis pack/manifest/modlock.json :
  python3 pack/scripts/export-pack.py --use-lock

  # Exiger un JAR RustOpt universel (6 natifs Windows/Linux/macOS x86_64 + ARM64 — utilisé en CI) :
  python3 pack/scripts/export-pack.py --require-universal --rustopt-jar /chemin/rustopt-universal.jar

  # Export privé bêta incluant des JAR CurseForge déjà téléchargés dans un dossier local :
  python3 pack/scripts/export-pack.py --curseforge-dir /chemin/vers/cf-jars
"""
import argparse
import hashlib
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request
import zipfile
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
API_BASE = "https://api.modrinth.com/v2"
USER_AGENT = "BeyondEntropyExporter/1.0 (https://github.com/beyond-entropy)"

# Sécurité supplémentaire en plus des métadonnées Modrinth (client_side / server_side)
CLIENT_ONLY_SLUGS = {
    "sodium",
    "immediatelyfast",
    "entityculling",
    "mouse-tweaks",
    "controlling",
    "appleskin",
    "xaeros-minimap",
    "xaeros-world-map",
    "iris",
}

IGNORED_OVERRIDE_NAMES = {".DS_Store", "Thumbs.db", "Desktop.ini"}

SERVER_PROPERTIES_TEMPLATE = """# Beyond Entropy — Serveur Dédié Skyblock (Minecraft {mc} / NeoForge {loader_ver})
level-name=world
level-type=entropic_research\\:skyblock
motd=Beyond Entropy v{version} — Skyblock Expert Technomagique
difficulty=normal
enable-command-block=true
allow-flight=true
max-tick-time=60000
view-distance=10
simulation-distance=8
spawn-protection=0
online-mode=true
"""

USER_JVM_ARGS_TEMPLATE = """# Beyond Entropy — Arguments JVM recommandés (Java 21 LTS, 6 à 8 Go RAM)
-Xms6G
-Xmx8G
-XX:+UseG1GC
-XX:+ParallelRefProcEnabled
-XX:MaxGCPauseMillis=200
-XX:+UnlockExperimentalVMOptions
-XX:+DisableExplicitGC
-XX:G1NewSizePercent=30
-XX:G1MaxNewSizePercent=40
-XX:G1HeapRegionSize=8M
-XX:G1ReservePercent=20
-XX:InitiatingHeapOccupancyPercent=15
"""

START_SH_TEMPLATE = """#!/usr/bin/env bash
set -euo pipefail

MC_VERSION="{mc}"
NEOFORGE_VERSION="{loader_ver}"
INSTALLER="neoforge-${{NEOFORGE_VERSION}}-installer.jar"
INSTALLER_URL="https://maven.neoforged.net/releases/net/neoforged/neoforge/${{NEOFORGE_VERSION}}/${{INSTALLER}}"

if [ ! -f "eula.txt" ]; then
    echo "Accepte l'EULA Minecraft dans eula.txt (eula=true) puis relance ./start.sh"
    echo "eula=false" > eula.txt
    exit 1
fi

if [ ! -f "run.sh" ]; then
    echo "[Beyond Entropy] Installation de NeoForge ${{NEOFORGE_VERSION}}..."
    curl -fsSL "$INSTALLER_URL" -o "$INSTALLER"
    java -jar "$INSTALLER" --installServer
    rm -f "$INSTALLER"
fi

if [ -f "install-server-mods.py" ] && [ ! -f ".mods-installed" ]; then
    echo "[Beyond Entropy] Téléchargement des mods serveur Modrinth..."
    python3 install-server-mods.py && touch .mods-installed
fi

exec ./run.sh "$@"
"""

START_BAT_TEMPLATE = """@echo off
setlocal enabledelayedexpansion
set NEOFORGE_VERSION={loader_ver}
set INSTALLER=neoforge-%NEOFORGE_VERSION%-installer.jar
set INSTALLER_URL=https://maven.neoforged.net/releases/net/neoforged/neoforge/%NEOFORGE_VERSION%/%INSTALLER%

if not exist eula.txt (
    echo eula=false> eula.txt
    echo Accepte l'EULA Minecraft dans eula.txt ^(eula=true^) puis relance start.bat
    pause
    exit /b 1
)

if not exist run.bat (
    echo [Beyond Entropy] Installation de NeoForge %NEOFORGE_VERSION%...
    curl -fsSL "%INSTALLER_URL%" -o "%INSTALLER%"
    java -jar "%INSTALLER%" --installServer
    del /q "%INSTALLER%"
)

if exist install-server-mods.py if not exist .mods-installed (
    echo [Beyond Entropy] Telechargement des mods serveur Modrinth...
    python install-server-mods.py && type nul > .mods-installed
)

call run.bat %*
"""

INSTALL_SERVER_MODS_PY = r'''#!/usr/bin/env python3
"""Télécharge les mods serveur Modrinth vérifiés par SHA-512 depuis server-mods.json."""
import hashlib
import json
import urllib.request
from pathlib import Path

USER_AGENT = "BeyondEntropyServerInstaller/1.0"


def sha512(path: Path) -> str:
    h = hashlib.sha512()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def main() -> None:
    root = Path(__file__).resolve().parent
    data = json.loads((root / "server-mods.json").read_text(encoding="utf-8"))
    mods_dir = root / "mods"
    mods_dir.mkdir(parents=True, exist_ok=True)

    for entry in data.get("files", []):
        dest = root / entry["path"]
        expected = entry.get("hashes", {}).get("sha512")
        if dest.exists() and expected and sha512(dest) == expected:
            print(f"[OK] {dest.name}")
            continue
        url = entry["downloads"][0]
        print(f"[DL] {dest.name}...")
        req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
        tmp = dest.with_suffix(dest.suffix + ".part")
        with urllib.request.urlopen(req, timeout=60) as resp, open(tmp, "wb") as out:
            while True:
                chunk = resp.read(65536)
                if not chunk:
                    break
                out.write(chunk)
        if expected and sha512(tmp) != expected:
            tmp.unlink(missing_ok=True)
            raise RuntimeError(f"Checksum mismatch for {dest.name}")
        tmp.replace(dest)

    cf = data.get("curseforge_manual", [])
    if cf:
        print("\nMods CurseForge-only à ajouter manuellement dans mods/ :")
        for m in cf:
            print(f"  - {m['name']} : https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")


if __name__ == "__main__":
    main()
'''


def api_get(path: str):
    req = urllib.request.Request(f"{API_BASE}{path}", headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=25) as resp:
        return json.loads(resp.read().decode("utf-8"))


def pick_best_version(versions: list[dict]) -> dict | None:
    if not versions:
        return None
    for vtype in ("release", "beta", "alpha"):
        for v in versions:
            if v.get("version_type") == vtype:
                return v
    return versions[0]


def normalize_env_value(raw: str | None) -> str:
    if raw in ("required", "optional", "unsupported"):
        return raw
    return "required"


def resolve_modrinth_recursive(
    project_id_or_slug: str,
    mc_version: str,
    loader: str,
    visited: set[str],
    resolved: list[dict],
    failed: list[tuple[str, str]],
) -> bool:
    if project_id_or_slug in visited:
        return True

    loaders_q = urllib.parse.quote(json.dumps([loader]))
    versions_q = urllib.parse.quote(json.dumps([mc_version]))
    try:
        project = api_get(f"/project/{urllib.parse.quote(project_id_or_slug)}")
        canonical_id = project["id"]
        slug = project["slug"]
        if canonical_id in visited or slug in visited:
            return True
        visited.update({canonical_id, slug, project_id_or_slug})

        versions = api_get(f"/project/{canonical_id}/version?loaders={loaders_q}&game_versions={versions_q}")
    except urllib.error.HTTPError as e:
        failed.append((project_id_or_slug, f"HTTP {e.code}"))
        return False
    except Exception as e:
        failed.append((project_id_or_slug, str(e)))
        return False

    best = pick_best_version(versions)
    if not best:
        failed.append((slug, f"No {mc_version}/{loader} version on Modrinth"))
        return False

    files = best.get("files", [])
    primary = next((f for f in files if f.get("primary")), files[0] if files else None)
    if not primary:
        failed.append((slug, "No primary jar file"))
        return False

    client_env = normalize_env_value(project.get("client_side"))
    server_env = "unsupported" if slug in CLIENT_ONLY_SLUGS else normalize_env_value(project.get("server_side"))

    resolved.append({
        "project_id": canonical_id,
        "slug": slug,
        "title": project.get("title", slug),
        "version_id": best["id"],
        "version_number": best.get("version_number", "unknown"),
        "path": f"mods/{primary['filename']}",
        "hashes": {
            "sha1": primary.get("hashes", {}).get("sha1", ""),
            "sha512": primary.get("hashes", {}).get("sha512", ""),
        },
        "env": {
            "client": client_env,
            "server": server_env,
        },
        "downloads": [primary["url"]],
        "fileSize": primary.get("size", 0),
    })

    for dep in best.get("dependencies", []):
        if dep.get("dependency_type") != "required":
            continue
        dep_pid = dep.get("project_id")
        if dep_pid and dep_pid not in visited:
            resolve_modrinth_recursive(dep_pid, mc_version, loader, visited, resolved, failed)

    return True


def inspect_rustopt_natives(jar_path: Path) -> list[str]:
    with zipfile.ZipFile(jar_path, "r") as zf:
        return sorted(
            name for name in zf.namelist()
            if name.startswith("natives/") and name.endswith((".so", ".dll", ".dylib"))
        )


def resolve_local_jar(explicit: str | None, pattern_dir: Path, glob_expr: str) -> Path | None:
    if explicit:
        p = Path(explicit).expanduser().resolve()
        if not p.is_file():
            raise FileNotFoundError(f"JAR introuvable : {p}")
        return p
    matches = sorted(pattern_dir.glob(glob_expr), key=lambda p: p.stat().st_mtime, reverse=True)
    return matches[0] if matches else None


def add_dir_to_zip(zf: zipfile.ZipFile, src_dir: Path, arc_prefix: str) -> int:
    count = 0
    for path in sorted(src_dir.rglob("*")):
        if path.is_dir() or path.name in IGNORED_OVERRIDE_NAMES:
            continue
        rel = path.relative_to(src_dir).as_posix()
        arc = f"{arc_prefix}/{rel}" if arc_prefix else rel
        zf.write(path, arc)
        count += 1
    return count


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def resolve_or_load_mods(manifest: dict, lock_path: Path, use_lock: bool, write_lock: bool) -> dict:
    if use_lock:
        if not lock_path.is_file():
            raise FileNotFoundError(f"Lockfile introuvable : {lock_path} (lance d'abord avec --lock)")
        return json.loads(lock_path.read_text(encoding="utf-8"))

    mc_version = manifest["minecraft"]
    loader = manifest["loader"]
    visited: set[str] = set()
    resolved: list[dict] = []
    failed: list[tuple[str, str]] = []
    curseforge_manual: list[dict] = []

    for mod in manifest["mods"]:
        if mod.get("status") == "local":
            continue
        platform = mod.get("platform")
        slug = mod.get("slug")
        if platform == "modrinth" and slug:
            resolve_modrinth_recursive(slug, mc_version, loader, visited, resolved, failed)
        elif platform == "curseforge" and slug:
            before = len(failed)
            ok = resolve_modrinth_recursive(slug, mc_version, loader, visited, resolved, failed)
            if not ok:
                if len(failed) > before:
                    failed.pop()
                curseforge_manual.append({
                    "id": mod["id"],
                    "name": mod["name"],
                    "slug": slug,
                    "category": mod.get("category", "misc"),
                    "client_only": slug in CLIENT_ONLY_SLUGS,
                })

    # Dédoublonnage par chemin cible (au cas où deux dépendances pointent le même jar)
    dedup: dict[str, dict] = {}
    for entry in resolved:
        dedup[entry["path"]] = entry
    files = sorted(dedup.values(), key=lambda e: e["path"])

    lock_data = {
        "schema": 1,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "minecraft": mc_version,
        "loader": loader,
        "loaderVersion": manifest["loaderVersion"],
        "modrinth_files": files,
        "curseforge_manual": curseforge_manual,
        "unresolved": [{"slug": s, "reason": r} for s, r in failed],
    }

    if not files:
        sample = failed[:3]
        raise RuntimeError(
            f"Aucun mod Modrinth n'a pu être résolu (réseau indisponible ?). "
            f"Exemples d'erreurs : {sample}. Utilise --use-lock ou --skip-modrinth en mode hors-ligne."
        )

    if write_lock:
        lock_path.write_text(json.dumps(lock_data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        print(f"[OK] Lockfile mis à jour : {lock_path} ({len(files)} mods Modrinth, {len(curseforge_manual)} CurseForge-only)")

    return lock_data


def build_mrpack(
    out_path: Path,
    version: str,
    manifest: dict,
    lock_data: dict,
    er_jar: Path,
    rustopt_jar: Path | None,
    curseforge_dir: Path | None,
) -> dict:
    index_files = [
        {
            "path": f["path"],
            "hashes": f["hashes"],
            "env": f["env"],
            "downloads": f["downloads"],
            "fileSize": f["fileSize"],
        }
        for f in lock_data["modrinth_files"]
    ]

    modrinth_index = {
        "formatVersion": 1,
        "game": "minecraft",
        "versionId": version,
        "name": manifest["name"],
        "summary": "Skyblock expert technomagique (T0-T12) centré sur Entropic Research + RustOpt.",
        "files": index_files,
        "dependencies": {
            "minecraft": manifest["minecraft"],
            "neoforge": manifest["loaderVersion"],
        },
    }

    bundled_cf_jars: list[str] = []
    override_count = 0

    with zipfile.ZipFile(out_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        zf.writestr("modrinth.index.json", json.dumps(modrinth_index, indent=2, ensure_ascii=False) + "\n")

        # Mods maison universels dans overrides/mods/
        zf.write(er_jar, f"overrides/mods/{er_jar.name}")
        override_count += 1
        if rustopt_jar:
            zf.write(rustopt_jar, f"overrides/mods/{rustopt_jar.name}")
            override_count += 1

        # Optionnel : embarquer des JAR CurseForge locaux pour une bêta privée
        if curseforge_dir:
            for jar in sorted(curseforge_dir.glob("*.jar")):
                zf.write(jar, f"overrides/mods/{jar.name}")
                bundled_cf_jars.append(jar.name)
                override_count += 1

        # Overrides pack : config, defaultconfigs, kubejs
        for folder in ("config", "defaultconfigs", "kubejs"):
            src = REPO_ROOT / "pack" / folder
            if src.exists():
                override_count += add_dir_to_zip(zf, src, f"overrides/{folder}")

        # Guide rapide des mods CurseForge-only (si non embarqués)
        if lock_data["curseforge_manual"] and not bundled_cf_jars:
            lines = [
                f"# Beyond Entropy v{version} — Mods CurseForge complémentaires",
                "",
                "Les mods ci-dessous ne sont hébergés que sur CurseForge. Dans PrismLauncher :",
                "Modifier l'instance → Mods → Télécharger des mods → CurseForge, puis cocher :",
                "",
            ]
            for m in lock_data["curseforge_manual"]:
                lines.append(f"- **{m['name']}** : https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
            zf.writestr("overrides/CURSEFORGE_MODS.md", "\n".join(lines) + "\n")
            override_count += 1

    return {
        "path": out_path,
        "modrinth_files": len(index_files),
        "overrides": override_count,
        "bundled_cf": len(bundled_cf_jars),
        "sha256": sha256_file(out_path),
    }


def build_server_pack(
    out_path: Path,
    version: str,
    manifest: dict,
    lock_data: dict,
    er_jar: Path,
    rustopt_jar: Path | None,
    curseforge_dir: Path | None,
) -> dict:
    server_files = [
        {
            "path": f["path"],
            "hashes": f["hashes"],
            "downloads": f["downloads"],
            "fileSize": f["fileSize"],
            "title": f.get("title", f["slug"]),
            "version": f.get("version_number", ""),
        }
        for f in lock_data["modrinth_files"]
        if f.get("env", {}).get("server", "required") != "unsupported"
    ]
    server_cf = [m for m in lock_data["curseforge_manual"] if not m.get("client_only")]

    mc = manifest["minecraft"]
    loader_ver = manifest["loaderVersion"]

    with zipfile.ZipFile(out_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        zf.write(er_jar, f"mods/{er_jar.name}")
        if rustopt_jar:
            zf.write(rustopt_jar, f"mods/{rustopt_jar.name}")
        if curseforge_dir:
            for jar in sorted(curseforge_dir.glob("*.jar")):
                zf.write(jar, f"mods/{jar.name}")

        for folder in ("config", "defaultconfigs", "kubejs"):
            src = REPO_ROOT / "pack" / folder
            if src.exists():
                add_dir_to_zip(zf, src, folder)

        zf.writestr(
            "server.properties",
            SERVER_PROPERTIES_TEMPLATE.format(mc=mc, loader_ver=loader_ver, version=version),
        )
        zf.writestr("user_jvm_args.txt", USER_JVM_ARGS_TEMPLATE)

        start_sh_info = zipfile.ZipInfo("start.sh")
        start_sh_info.external_attr = 0o755 << 16
        zf.writestr(start_sh_info, START_SH_TEMPLATE.format(mc=mc, loader_ver=loader_ver))

        zf.writestr("start.bat", START_BAT_TEMPLATE.format(mc=mc, loader_ver=loader_ver).replace("\n", "\r\n"))

        installer_info = zipfile.ZipInfo("install-server-mods.py")
        installer_info.external_attr = 0o755 << 16
        zf.writestr(installer_info, INSTALL_SERVER_MODS_PY)

        zf.writestr(
            "server-mods.json",
            json.dumps(
                {
                    "minecraft": mc,
                    "neoforge": loader_ver,
                    "version": version,
                    "files": server_files,
                    "curseforge_manual": server_cf,
                },
                indent=2,
                ensure_ascii=False,
            ) + "\n",
        )

        readme = [
            f"Beyond Entropy v{version} — Pack Serveur Dédié Universel (Linux / macOS / Windows)",
            "=" * 76,
            f"Minecraft : {mc} · NeoForge : {loader_ver} · Java : 21 LTS",
            "",
            "1. Modifie eula.txt (eula=true) après le premier lancement.",
            "2. Linux / macOS : ./start.sh",
            "   Windows       : start.bat",
            "   (Installe NeoForge et télécharge automatiquement tous les mods serveur Modrinth.)",
            "3. Le monde Skyblock (level-type=entropic_research:skyblock) est déjà préconfiguré",
            "   dans server.properties.",
            "",
        ]
        if server_cf:
            readme.append("Mods CurseForge-only à copier dans mods/ :")
            for m in server_cf:
                readme.append(f"  - {m['name']} : https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
        zf.writestr("README-SERVER.txt", "\n".join(readme) + "\n")

    return {
        "path": out_path,
        "server_modrinth_files": len(server_files),
        "server_cf_manual": len(server_cf),
        "sha256": sha256_file(out_path),
    }


def write_report(
    report_path: Path,
    version: str,
    manifest: dict,
    lock_data: dict,
    mrpack_info: dict,
    server_info: dict,
    er_jar: Path,
    rustopt_jar: Path | None,
    rustopt_natives: list[str],
) -> None:
    lines = [
        f"# Beyond Entropy v{version} — Rapport d'export universel",
        "",
        f"- **Minecraft** : `{manifest['minecraft']}` · **NeoForge** : `{manifest['loaderVersion']}`",
        f"- **Entropic Research** : `{er_jar.name}`",
        f"- **RustOpt** : `{rustopt_jar.name if rustopt_jar else 'absent'}` "
        f"({len(rustopt_natives)} binaire(s) natif(s) : {', '.join(rustopt_natives) or 'aucun'})",
        f"- **Client `.mrpack`** : `{mrpack_info['path'].name}` (`sha256: {mrpack_info['sha256']}`)",
        f"- **Serveur `.zip`** : `{server_info['path'].name}` (`sha256: {server_info['sha256']}`)",
        "",
        f"## Mods Modrinth résolus ({len(lock_data['modrinth_files'])})",
        "",
        "| Mod | Version | Client | Serveur |",
        "|---|---|---:|---:|",
    ]
    for f in lock_data["modrinth_files"]:
        lines.append(
            f"| {f.get('title', f['slug'])} (`{f['slug']}`) | `{f.get('version_number', '')}` "
            f"| {f['env']['client']} | {f['env']['server']} |"
        )
    if lock_data["curseforge_manual"]:
        lines.extend(["", f"## Mods CurseForge-only ({len(lock_data['curseforge_manual'])})", ""])
        for m in lock_data["curseforge_manual"]:
            lines.append(f"- **{m['name']}** — https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
    if lock_data.get("unresolved"):
        lines.extend(["", "## Mods non résolus", ""])
        for u in lock_data["unresolved"]:
            lines.append(f"- `{u['slug']}` : {u['reason']}")
    report_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Exporte Beyond Entropy en .mrpack universel + pack serveur dédié.")
    parser.add_argument("--output-dir", default=str(REPO_ROOT / "dist"), help="Dossier de sortie (défaut: dist/)")
    parser.add_argument("--er-jar", help="Chemin explicite vers entropic_research-*.jar")
    parser.add_argument("--rustopt-jar", help="Chemin explicite vers rustopt-*.jar (recommandé : JAR universel 6-OS)")
    parser.add_argument("--curseforge-dir", help="Dossier optionnel contenant les JAR CurseForge-only à embarquer (bêta privée)")
    parser.add_argument("--lock", action="store_true", help="Écrire/mettre à jour pack/manifest/modlock.json")
    parser.add_argument("--use-lock", action="store_true", help="Lire les versions verrouillées depuis pack/manifest/modlock.json (hors-ligne)")
    parser.add_argument("--skip-modrinth", action="store_true", help="Ne pas interroger Modrinth (export squelette overrides + mods maison uniquement)")
    parser.add_argument("--require-universal", action="store_true", help="Échouer si RustOpt n'embarque pas les 6 natifs multi-OS")
    args = parser.parse_args()

    manifest = json.loads((REPO_ROOT / "pack/manifest/modlist.json").read_text(encoding="utf-8"))
    version = (REPO_ROOT / "VERSION").read_text(encoding="utf-8").strip() or manifest["version"]
    lock_path = REPO_ROOT / "pack/manifest/modlock.json"

    er_jar = resolve_local_jar(args.er_jar, REPO_ROOT / "mod/build/libs", "entropic_research-*.jar")
    if er_jar is None:
        print("Erreur : entropic_research-*.jar introuvable. Compile d'abord : ./mod/gradlew -p mod build", file=sys.stderr)
        return 1

    rustopt_jar = resolve_local_jar(args.rustopt_jar, REPO_ROOT / "rustopt/build/libs", "rustopt-*.jar")
    rustopt_natives: list[str] = []
    if rustopt_jar is not None:
        rustopt_natives = inspect_rustopt_natives(rustopt_jar)
        if len(rustopt_natives) < 6:
            msg = (
                f"RustOpt ({rustopt_jar.name}) n'embarque que {len(rustopt_natives)}/6 binaires natifs "
                f"({', '.join(rustopt_natives) or 'aucun'}). Utilise le workflow export-modpack.yml ou "
                f"rustopt-universal.yml pour un export 100 % multi-OS."
            )
            if args.require_universal:
                print(f"[ERROR] {msg}", file=sys.stderr)
                return 1
            print(f"[WARN] {msg}")
        else:
            print(f"[OK] RustOpt universel vérifié (6/6 natifs : Windows/Linux/macOS x86_64 & ARM64)")
    elif args.require_universal:
        print("[ERROR] Aucun JAR RustOpt trouvé alors que --require-universal est activé.", file=sys.stderr)
        return 1

    if args.skip_modrinth:
        lock_data = {
            "schema": 1,
            "minecraft": manifest["minecraft"],
            "loader": manifest["loader"],
            "loaderVersion": manifest["loaderVersion"],
            "modrinth_files": [],
            "curseforge_manual": [
                {"id": m["id"], "name": m["name"], "slug": m["slug"], "client_only": m["slug"] in CLIENT_ONLY_SLUGS}
                for m in manifest["mods"]
                if m.get("platform") == "curseforge" and m.get("slug")
            ],
            "unresolved": [],
        }
    else:
        lock_data = resolve_or_load_mods(manifest, lock_path, use_lock=args.use_lock, write_lock=args.lock)

    out_dir = Path(args.output_dir).expanduser().resolve()
    out_dir.mkdir(parents=True, exist_ok=True)
    cf_dir = Path(args.curseforge_dir).expanduser().resolve() if args.curseforge_dir else None

    mrpack_path = out_dir / f"Beyond-Entropy-{version}.mrpack"
    server_path = out_dir / f"Beyond-Entropy-{version}-server.zip"
    report_path = out_dir / f"Beyond-Entropy-{version}-export-report.md"

    mrpack_info = build_mrpack(mrpack_path, version, manifest, lock_data, er_jar, rustopt_jar, cf_dir)
    server_info = build_server_pack(server_path, version, manifest, lock_data, er_jar, rustopt_jar, cf_dir)
    write_report(report_path, version, manifest, lock_data, mrpack_info, server_info, er_jar, rustopt_jar, rustopt_natives)

    print(f"[OK] Client .mrpack : {mrpack_path} ({mrpack_info['modrinth_files']} mods Modrinth + {mrpack_info['overrides']} overrides)")
    print(f"[OK] Serveur .zip   : {server_path} ({server_info['server_modrinth_files']} mods serveur Modrinth, {server_info['server_cf_manual']} CF-only)")
    print(f"[OK] Rapport        : {report_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
