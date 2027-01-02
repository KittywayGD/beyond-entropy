#!/usr/bin/env python3
"""
Export universel du modpack Beyond Entropy :
  - Client ouvert Modrinth `.mrpack`
  - Client CurseForge `.zip` (100 % des mods téléchargés en 1 clic, y compris les 16 mods CurseForge-only)
  - Pack Serveur Dédié multi-OS `.zip`

Formats produits dans dist/ (ou --output-dir) :
  1. Beyond-Entropy-<version>.mrpack
     Format ouvert Modrinth v1 importable directement dans PrismLauncher, Modrinth App,
     ATLauncher, MultiMC, GDLauncher (Windows / Linux / macOS · x86_64 & ARM64).
  2. Beyond-Entropy-<version>-curseforge.zip
     Format officiel CurseForge v1 (`manifest.json` + `modlist.html` + `overrides/`)
     importable dans CurseForge App, PrismLauncher, ATLauncher, GDLauncher et prêt pour
     publication CurseForge : télécharge légalement 100 % des mods (Modrinth + CurseForge-only)
     en 1 clic tout en embarquant Entropic Research et RustOpt universel 6-OS dans `overrides/mods/`.
  3. Beyond-Entropy-<version>-server.zip
     Pack serveur dédié multi-OS prêt à l'emploi :
       - mods maison (Entropic Research + RustOpt universel 6 plateformes)
       - config/, defaultconfigs/, kubejs/
       - server.properties préconfiguré (level-type=entropic_research\\:skyblock)
       - user_jvm_args.txt (G1GC optimisé 6-8 Go)
       - start.sh (Linux/macOS) + start.bat (Windows) + install-server-mods.py
  4. Beyond-Entropy-<version>-export-report.md
     Inventaire complet des mods verrouillés (Modrinth SHA-512 + CurseForge projectID/fileID).

Usage :
  # Export complet (Modrinth + CurseForge + Serveur) et mise à jour des lockfiles :
  python3 pack/scripts/export-pack.py --lock

  # Export 100 % hors-ligne / reproductible depuis pack/manifest/modlock.json + cflock.json :
  python3 pack/scripts/export-pack.py --use-lock

  # Résolution CurseForge via clé API officielle (résout récursivement les dépendances) :
  CURSEFORGE_API_KEY=... python3 pack/scripts/export-pack.py --lock

  # Importer les projectID/fileID directement depuis une instance PrismLauncher (sans clé API) :
  python3 pack/scripts/export-pack.py --use-lock --from-prism-instance "/chemin/vers/minecraft" --lock-cf

  # Exiger un JAR RustOpt universel (6 natifs Windows/Linux/macOS x86_64 + ARM64 — utilisé en CI) :
  python3 pack/scripts/export-pack.py --require-universal --rustopt-jar /chemin/rustopt-universal.jar
"""
import argparse
import concurrent.futures
import hashlib
import html
import json
import os
import sys
import time
try:
    import tomllib  # Python 3.11+
except ModuleNotFoundError:  # Python 3.10 fallback
    tomllib = None
import urllib.error
import urllib.parse
import urllib.request
import zipfile
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
API_BASE = "https://api.modrinth.com/v2"
CF_API_BASE = "https://api.curseforge.com/v1"
CFWIDGET_BASE = "https://api.cfwidget.com"
CF_GAME_MINECRAFT = 432
CF_CLASS_MODS = 6
CF_LOADER_NEOFORGE = 6
CF_REL_REQUIRED = 3
USER_AGENT = "BeyondEntropyExporter/1.0 (https://github.com/beyond-entropy)"

# Correspondance canonique slug -> projectID CurseForge pour éviter les recherches par slug
# fragiles sur l'API CurseForge Core v1 (les slugs Modrinth/CurseForge diffèrent souvent).
CURSEFORGE_PROJECT_IDS: dict[str, int] = {
    "ad-astra": 635042,
    "advancedae": 1084104,
    "ae2": 223794,
    "appflux": 965012,
    "appleskin": 248787,
    "applied-botanical-machinery": 1766519,
    "applied-energistics-2": 223794,
    "applied-enhancements": 1665696,
    "applied-flux": 965012,
    "applied-mekanistics": 574300,
    "architectury": 419699,
    "architectury-api": 419699,
    "ars-energistique": 905641,
    "ars-nouveau": 401955,
    "balm": 531761,
    "better-advanced-tooltips": 1637623,
    "bookshelf": 228525,
    "bookshelf-lib": 228525,
    "botania-revived": 1725641,
    "botany-pots": 353928,
    "botany-trees": 411357,
    "brandons-core": 231382,
    "building-gadgets": 298187,
    "cable-facades": 1140577,
    "cloth-config": 348521,
    "cobblegen-galore": 1108467,
    "codechicken-lib": 242818,
    "codechicken-lib-1-8": 242818,
    "common-storage-lib": 1028211,
    "construction-sticks": 1156098,
    "controlling": 250398,
    "corpse": 316582,
    "crafting-tweaks": 233071,
    "curios": 309927,
    "draconic-evolution": 223565,
    "emi": 580555,
    "emi-loot": 681783,
    "emi-qol-tweaks": 1623482,
    "entityculling": 448233,
    "entropic-research": 1910394,
    "ex-pattern-provider": 892005,
    "farmers-delight": 398521,
    "ferrite-core": 429235,
    "ferritecore": 429235,
    "flux-networks": 248020,
    "ftb-chunks-forge": 314906,
    "ftb-chunks-neoforge": 314906,
    "ftb-library-forge": 404465,
    "ftb-quests-forge": 289412,
    "ftb-quests-neoforge": 289412,
    "ftb-teams-forge": 404468,
    "ftb-ultimine-forge": 386134,
    "ftb-ultimine-neoforge": 386134,
    "ftb-xmod-compat": 889915,
    "functional-storage": 556861,
    "fusion-connected-textures": 854949,
    "fzzy-config": 1005914,
    "geckolib": 388172,
    "glodium": 957920,
    "guideme": 1173950,
    "hostile-neural-networks": 552574,
    "immediatelyfast": 686911,
    "inventory-tweaks-refoxed": 976858,
    "iron-furnaces": 237664,
    "jade": 324717,
    "jei": 238222,
    "kotlin-for-forge": 351264,
    "kubejs": 238086,
    "laserio": 626839,
    "ldlib": 626676,
    "ldlib2": 626676,
    "libx": 412525,
    "lithium": 360438,
    "mega-cells": 622112,
    "megacells": 622112,
    "mekanism": 268560,
    "mekanism-extras": 1026040,
    "mekanism-generators": 268566,
    "me-requester": 688367,
    "merequester": 688367,
    "mezzconfig": 1689768,
    "modernfix": 790626,
    "mouse-tweaks": 60089,
    "omnisequence-transfinite": 1624558,
    "openblocks-elevator": 250832,
    "papyrus-config-lib": 438332,
    "patchouli": 306770,
    "pipez": 443900,
    "placebo": 283644,
    "polymorph": 388800,
    "powah-rearchitected": 633483,
    "prickle": 1023259,
    "productivebees": 377897,
    "re-avaritia": 623969,
    "rechiseled": 558998,
    "resourceful-config": 714059,
    "resourceful-lib": 570073,
    "rhino": 416294,
    "rustopt": 1910385,
    "searchables": 858542,
    "sodium": 394468,
    "sophisticated-backpacks": 422301,
    "sophisticated-core": 618298,
    "sophisticated-storage": 619320,
    "spark": 361579,
    "squat-grow": 515698,
    "supermartijn642s-config-lib": 438332,
    "supermartijn642s-core-lib": 454372,
    "titanium": 287342,
    "trash-cans": 394535,
    "xaeros-minimap": 263420,
    "xaeros-world-map": 317780,
}

# Versions Modrinth / CurseForge épinglées pour éviter des renommages cassants
# (ex. SuperMartijn642's Config Lib -> Papyrus 1.0+ change le modId en 'papyrus' et casse Trash Cans / Rechiseled)
PINNED_MODRINTH_VERSIONS: dict[str, str] = {
    "LN9BxssP": "qKL9jM75",
    "papyrus-config-lib": "qKL9jM75",
    "supermartijn642s-config-lib": "qKL9jM75",
}
PINNED_CURSEFORGE_FILES: dict[int, int] = {
    438332: 5546996,
    412525: 8813062,
}

# Dépendances requises des mods CurseForge-only (FTB, Botania Revived, Powah).
# Garantit un pack CurseForge autonome même sans CURSEFORGE_API_KEY (mode CFWidget).
CURSEFORGE_REQUIRED_EXTRA_DEPS: list[tuple[str, int]] = [
    ("architectury-api", 419699),
    ("ftb-library-forge", 404465),
    ("ftb-teams-forge", 404468),
    ("curios", 309927),
    ("patchouli", 306770),
    ("libx", 412525),
]

# Mods dont les métadonnées Modrinth indiquent 'optional' mais qui sont strictement obligatoires
# côté client ET serveur pour Beyond Entropy (scripts KubeJS, objets personnalisés au démarrage).
FORCE_REQUIRED_ENV_SLUGS = {
    "kubejs",
    "rhino",
}

SLUG_ALIASES: dict[str, str] = {
    "papyrus-config-lib": "supermartijn642s-config-lib",
    "applied-energistics-2": "ae2",
    "applied-flux": "appflux",
    "bookshelf": "bookshelf-lib",
    "codechicken-lib-1-8": "codechicken-lib",
    "ferritecore": "ferrite-core",
    "me-requester": "merequester",
}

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

if [ -f "install-server-mods.py" ]; then
    echo "[Beyond Entropy] Vérification et téléchargement des mods serveur..."
    python3 install-server-mods.py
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
    if errorlevel 1 (
        echo [ERREUR] Echec du telechargement de NeoForge.
        pause
        exit /b 1
    )
    java -jar "%INSTALLER%" --installServer
    if errorlevel 1 (
        echo [ERREUR] Echec de l'installation de NeoForge.
        pause
        exit /b 1
    )
    del /q "%INSTALLER%"
)

if exist install-server-mods.py (
    echo [Beyond Entropy] Verification et telechargement des mods serveur...
    python install-server-mods.py
    if errorlevel 1 (
        echo [ERREUR] Installation des mods serveur incomplete. Corrige les erreurs ci-dessus avant de relancer.
        pause
        exit /b 1
    )
)

call run.bat %*
"""

INSTALL_SERVER_MODS_PY = r'''#!/usr/bin/env python3
"""Télécharge les mods serveur Modrinth (SHA-512) et vérifie tous les compléments CurseForge requis."""
import hashlib
import json
import sys
import urllib.request
from pathlib import Path

USER_AGENT = "BeyondEntropyServerInstaller/1.0"


def sha512(path: Path) -> str:
    h = hashlib.sha512()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def sha256_bytes(raw: bytes) -> str:
    return hashlib.sha256(raw).hexdigest()


def has_manual_jar(mods_dir: Path, entry: dict, existing_names: list[str]) -> bool:
    target = str(entry.get("filename") or "").strip()
    if target and (mods_dir / target).is_file():
        return True
    slug_prefix = str(entry.get("slug") or "").lower().replace("-", "").replace("_", "")
    id_prefix = str(entry.get("id") or "").lower().replace("-", "").replace("_", "")
    for name in existing_names:
        norm = name.lower().replace("-", "").replace("_", "")
        if target and name.lower() == target.lower():
            return True
        if id_prefix and len(id_prefix) >= 4 and norm.startswith(id_prefix):
            return True
        if slug_prefix and len(slug_prefix) >= 4 and norm.startswith(slug_prefix):
            return True
    return False


def main() -> int:
    root = Path(__file__).resolve().parent
    manifest_path = root / "server-mods.json"
    raw_manifest = manifest_path.read_bytes()
    manifest_hash = sha256_bytes(raw_manifest)
    marker_path = root / ".mods-installed"
    data = json.loads(raw_manifest.decode("utf-8"))
    mods_dir = root / "mods"
    mods_dir.mkdir(parents=True, exist_ok=True)

    # Voie rapide : marqueur correspondant exactement à server-mods.json ET tous les fichiers présents
    if marker_path.is_file() and marker_path.read_text(encoding="utf-8").strip() == manifest_hash:
        all_mr_present = all((root / entry["path"]).is_file() for entry in data.get("files", []))
        existing_jars = [p.name for p in mods_dir.glob("*.jar")]
        all_cf_present = all(has_manual_jar(mods_dir, m, existing_jars) for m in data.get("curseforge_manual", []))
        if all_mr_present and all_cf_present:
            print("[OK] Tous les mods serveur sont déjà installés et à jour.")
            return 0

    if marker_path.is_file():
        marker_path.unlink(missing_ok=True)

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

    existing_jars = [p.name for p in mods_dir.glob("*.jar")]
    missing_cf = [m for m in data.get("curseforge_manual", []) if not has_manual_jar(mods_dir, m, existing_jars)]
    if missing_cf:
        print("\n[ERREUR] Mods CurseForge-only obligatoires manquants dans mods/ :", file=sys.stderr)
        for m in missing_cf:
            target = m.get("filename") or f"{m['slug']}.jar"
            pid = m.get("project_id")
            fid = m.get("file_id")
            cf_ref = f" (CF {pid}/{fid})" if pid and fid else ""
            print(
                f"  - {m['name']} -> fichier attendu : {target}{cf_ref}\n"
                f"    https://www.curseforge.com/minecraft/mc-mods/{m['slug']}",
                file=sys.stderr,
            )
        print("\nCopie ces JAR dans mods/ puis relance le serveur.", file=sys.stderr)
        return 1

    marker_path.write_text(manifest_hash + "\n", encoding="utf-8")
    print("[OK] Tous les mods serveur (Modrinth + CurseForge) sont présents et vérifiés.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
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

        pinned_vid = PINNED_MODRINTH_VERSIONS.get(canonical_id) or PINNED_MODRINTH_VERSIONS.get(slug)
        if pinned_vid:
            versions = [api_get(f"/version/{urllib.parse.quote(pinned_vid)}")]
        else:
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

    client_env = "required" if slug in FORCE_REQUIRED_ENV_SLUGS else normalize_env_value(project.get("client_side"))
    if slug in CLIENT_ONLY_SLUGS:
        server_env = "unsupported"
    elif slug in FORCE_REQUIRED_ENV_SLUGS:
        server_env = "required"
    else:
        server_env = normalize_env_value(project.get("server_side"))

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


def validate_modlock_against_manifest(manifest: dict, lock_data: dict) -> None:
    """Refuse l'export si modlock.json omet des mods du manifeste ou contient des entrées non résolues."""
    unresolved = lock_data.get("unresolved") or []
    if unresolved:
        sample = ", ".join(f"{u.get('slug')} ({u.get('reason')})" for u in unresolved[:8])
        raise RuntimeError(f"modlock.json contient {len(unresolved)} mod(s) non résolu(s) : {sample}")

    available = {
        SLUG_ALIASES.get(f["slug"], f["slug"])
        for f in (lock_data.get("modrinth_files", []) + lock_data.get("curseforge_manual", []))
    }
    missing = []
    for mod in manifest.get("mods", []):
        if mod.get("status") == "local":
            continue
        slug = mod.get("slug", "")
        norm = SLUG_ALIASES.get(slug, slug)
        if norm not in available:
            missing.append(f"{mod.get('id', slug)} ({slug})")
    if missing:
        raise RuntimeError(
            f"modlock.json est désynchronisé de modlist.json ({len(missing)} mod(s) manquant(s)) : "
            f"{', '.join(missing[:10])}. Relance avec --lock pour régénérer les verrous."
        )


def enrich_curseforge_manual_with_cflock(curseforge_manual: list[dict], cflock_path: Path) -> None:
    """Associe à chaque mod CurseForge-only son project_id, file_id et nom de fichier exact depuis cflock.json."""
    if not cflock_path.is_file():
        return
    cf_files = json.loads(cflock_path.read_text(encoding="utf-8")).get("files", [])
    by_pid = {int(f["projectID"]): f for f in cf_files if f.get("projectID")}
    by_slug = {SLUG_ALIASES.get(f["slug"], f["slug"]): f for f in cf_files if f.get("slug")}
    for m in curseforge_manual:
        slug = m.get("slug", "")
        pid = m.get("project_id") or CURSEFORGE_PROJECT_IDS.get(slug)
        cf_entry = by_pid.get(int(pid)) if pid else None
        if cf_entry is None:
            cf_entry = by_slug.get(SLUG_ALIASES.get(slug, slug))
        if cf_entry:
            m["project_id"] = int(cf_entry["projectID"])
            m["file_id"] = int(cf_entry["fileID"])
            m["filename"] = cf_entry.get("filename", "")


def resolve_or_load_mods(manifest: dict, lock_path: Path, use_lock: bool, write_lock: bool) -> dict:
    cflock_path = lock_path.parent / "cflock.json"
    if use_lock:
        if not lock_path.is_file():
            raise FileNotFoundError(f"Lockfile introuvable : {lock_path} (lance d'abord avec --lock)")
        lock_data = json.loads(lock_path.read_text(encoding="utf-8"))
        validate_modlock_against_manifest(manifest, lock_data)
        return lock_data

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
                entry = {
                    "id": mod["id"],
                    "name": mod["name"],
                    "slug": slug,
                    "category": mod.get("category", "misc"),
                    "client_only": slug in CLIENT_ONLY_SLUGS,
                }
                if mod.get("curseforge_id"):
                    entry["project_id"] = int(mod["curseforge_id"])
                curseforge_manual.append(entry)

    # Assure également la présence des dépendances connues des mods CurseForge-only (FTB, Ars, Botania)
    known_manual_slugs = {m["slug"] for m in curseforge_manual}
    for extra_slug, extra_pid in CURSEFORGE_REQUIRED_EXTRA_DEPS:
        if extra_slug in visited or extra_slug in known_manual_slugs:
            continue
        before = len(failed)
        ok = resolve_modrinth_recursive(extra_slug, mc_version, loader, visited, resolved, failed)
        if not ok:
            if len(failed) > before:
                failed.pop()
            curseforge_manual.append({
                "id": extra_slug.replace("-", "_"),
                "name": extra_slug,
                "slug": extra_slug,
                "category": "library",
                "client_only": extra_slug in CLIENT_ONLY_SLUGS,
                "project_id": int(extra_pid),
            })
            known_manual_slugs.add(extra_slug)

    enrich_curseforge_manual_with_cflock(curseforge_manual, cflock_path)

    # Dédoublonnage par chemin cible (au cas où deux dépendances pointent le même jar)
    dedup: dict[str, dict] = {}
    for entry in resolved:
        dedup[entry["path"]] = entry
    files = sorted(dedup.values(), key=lambda e: e["path"])
    curseforge_manual.sort(key=lambda e: e["slug"])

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

    validate_modlock_against_manifest(manifest, lock_data)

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
                target = f" (`{m['filename']}`)" if m.get("filename") else ""
                lines.append(f"- **{m['name']}**{target} : https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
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
            readme.append("Mods CurseForge-only à copier dans mods/ (versions cibles exactes) :")
            for m in server_cf:
                target = f" [{m['filename']}]" if m.get("filename") else ""
                readme.append(f"  - {m['name']}{target} : https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
        zf.writestr("README-SERVER.txt", "\n".join(readme) + "\n")

    return {
        "path": out_path,
        "server_modrinth_files": len(server_files),
        "server_cf_manual": len(server_cf),
        "sha256": sha256_file(out_path),
    }


def cf_api_get(path: str, api_key: str) -> dict:
    last_err: Exception | None = None
    for attempt in range(3):
        req = urllib.request.Request(
            f"{CF_API_BASE}{path}",
            headers={
                "User-Agent": USER_AGENT,
                "Accept": "application/json",
                "x-api-key": api_key,
            },
        )
        try:
            with urllib.request.urlopen(req, timeout=25) as resp:
                return json.loads(resp.read().decode("utf-8"))
        except urllib.error.HTTPError as e:
            last_err = e
            if e.code in (429, 500, 502, 503, 504) and attempt < 2:
                time.sleep(1.5 * (attempt + 1))
                continue
            raise
        except urllib.error.URLError as e:
            last_err = e
            if attempt < 2:
                time.sleep(1.5 * (attempt + 1))
                continue
            raise
    raise RuntimeError(f"CurseForge API error on {path}: {last_err}")


def cfwidget_get(project_id_or_slug: int | str) -> dict:
    if isinstance(project_id_or_slug, int):
        url = f"{CFWIDGET_BASE}/{project_id_or_slug}"
    else:
        url = f"{CFWIDGET_BASE}/minecraft/mc-mods/{urllib.parse.quote(project_id_or_slug)}"
    for attempt in range(2):
        req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
        with urllib.request.urlopen(req, timeout=25) as resp:
            if resp.status == 202 and attempt == 0:
                time.sleep(2.0)
                continue
            return json.loads(resp.read().decode("utf-8"))
    raise RuntimeError(f"CFWidget 202 timeout for {project_id_or_slug}")


def _is_wrong_loader(filename: str, versions: list[str]) -> bool:
    lower_v = {v.lower() for v in versions}
    if "neoforge" in lower_v:
        return False
    if "fabric" in lower_v or "quilt" in lower_v:
        return True
    lower_f = filename.lower()
    if ("fabric" in lower_f or "quilt" in lower_f) and "neoforge" not in lower_f:
        return True
    return False


def pick_best_cf_file(
    files: list[dict],
    mc_version: str,
    preferred_filename: str | None = None,
    is_official_api: bool = False,
) -> dict | None:
    if not files:
        return None

    def get_name(f: dict) -> str:
        return f.get("fileName", "") if is_official_api else f.get("name", "")

    def get_versions(f: dict) -> list[str]:
        return f.get("gameVersions", []) if is_official_api else f.get("versions", [])

    def get_type_rank(f: dict) -> int:
        if is_official_api:
            rt = f.get("releaseType", 1)
            return {1: 0, 2: 1, 3: 2}.get(rt, 3)
        t = str(f.get("type", "release")).lower()
        return {"release": 0, "beta": 1, "alpha": 2}.get(t, 3)

    def get_sort_key(f: dict) -> tuple[int, int]:
        return (get_type_rank(f), -int(f.get("id", 0)))

    # 1. Parité exacte avec la version verrouillée sur Modrinth si disponible
    if preferred_filename:
        pref_lower = preferred_filename.lower()
        for f in files:
            if get_name(f).lower() == pref_lower:
                return f

    # 2. Correspondance stricte mc_version + NeoForge
    strict = [
        f for f in files
        if mc_version in get_versions(f) and any(v.lower() == "neoforge" for v in get_versions(f))
    ]
    if strict:
        strict.sort(key=get_sort_key)
        return strict[0]

    # 3. Fallback mc_version sans tag NeoForge explicite (ex. bibliothèques multi-loader, hors Fabric/Quilt)
    mc_only = [
        f for f in files
        if mc_version in get_versions(f) and not _is_wrong_loader(get_name(f), get_versions(f))
    ]
    if mc_only:
        mc_only.sort(key=get_sort_key)
        return mc_only[0]

    # 4. Fallback 1.21 + NeoForge (ex. mods ciblant 1.21 compatibles 1.21.1)
    mc_minor = ".".join(mc_version.split(".")[:2])
    if mc_minor != mc_version:
        minor_nf = [
            f for f in files
            if mc_minor in get_versions(f) and any(v.lower() == "neoforge" for v in get_versions(f))
        ]
        if minor_nf:
            minor_nf.sort(key=get_sort_key)
            return minor_nf[0]

    return None


def collect_cf_targets(manifest: dict, modrinth_lock: dict, existing_cf_lock: dict | None = None) -> list[dict]:
    """Construit la liste complète de tous les mods à résoudre sur CurseForge."""
    targets_by_key: dict[str, dict] = {}
    modrinth_filenames: dict[str, str] = {}
    lock_pid_by_slug: dict[str, int] = {}
    if existing_cf_lock:
        for entry in existing_cf_lock.get("files", []):
            s = str(entry.get("slug", "")).strip().lower()
            if s and entry.get("projectID"):
                lock_pid_by_slug[s] = int(entry["projectID"])

    for mf in modrinth_lock.get("modrinth_files", []):
        slug = mf["slug"]
        fname = Path(mf["path"]).name
        modrinth_filenames[slug] = fname
        pid = CURSEFORGE_PROJECT_IDS.get(slug) or lock_pid_by_slug.get(slug.lower())
        key = f"id:{pid}" if pid else f"slug:{slug}"
        targets_by_key[key] = {
            "slug": slug,
            "project_id": pid,
            "name": mf.get("title", slug),
            "preferred_filename": fname,
            "client_only": slug in CLIENT_ONLY_SLUGS or mf.get("env", {}).get("server") == "unsupported",
        }

    for mod in manifest.get("mods", []):
        if mod.get("status") == "local":
            continue
        slug = mod.get("slug")
        if not slug:
            continue
        pid = mod.get("curseforge_id") or CURSEFORGE_PROJECT_IDS.get(slug) or lock_pid_by_slug.get(slug.lower())
        key = f"id:{pid}" if pid else f"slug:{slug}"
        if key not in targets_by_key:
            targets_by_key[key] = {
                "slug": slug,
                "project_id": pid,
                "name": mod.get("name", slug),
                "preferred_filename": modrinth_filenames.get(slug),
                "client_only": slug in CLIENT_ONLY_SLUGS,
            }

    for extra_slug, extra_pid in CURSEFORGE_REQUIRED_EXTRA_DEPS:
        key = f"id:{extra_pid}"
        if key not in targets_by_key:
            targets_by_key[key] = {
                "slug": extra_slug,
                "project_id": extra_pid,
                "name": extra_slug,
                "preferred_filename": modrinth_filenames.get(extra_slug),
                "client_only": extra_slug in CLIENT_ONLY_SLUGS,
            }

    return list(targets_by_key.values())


def resolve_curseforge_official(
    targets: list[dict],
    mc_version: str,
    api_key: str,
    existing_lock: dict | None = None,
) -> tuple[list[dict], list[dict]]:
    resolved_by_pid: dict[int, dict] = {}
    unresolved: list[dict] = []
    visited_pids: set[int] = set()
    lock_by_pid: dict[int, dict] = {
        int(e["projectID"]): e for e in (existing_lock or {}).get("files", []) if e.get("projectID")
    }
    mc_minor = ".".join(mc_version.split(".")[:2])

    def fetch_candidate_files(pid: int) -> list[dict]:
        # Cherche d'abord 1.21.1 + NeoForge, puis 1.21 + NeoForge, puis 1.21.1/1.21 sans filtre loader
        queries = [
            f"/mods/{pid}/files?gameVersion={urllib.parse.quote(mc_version)}&modLoaderType={CF_LOADER_NEOFORGE}&pageSize=50",
        ]
        if mc_minor != mc_version:
            queries.append(
                f"/mods/{pid}/files?gameVersion={urllib.parse.quote(mc_minor)}&modLoaderType={CF_LOADER_NEOFORGE}&pageSize=50"
            )
        queries.append(f"/mods/{pid}/files?gameVersion={urllib.parse.quote(mc_version)}&pageSize=50")
        if mc_minor != mc_version:
            queries.append(f"/mods/{pid}/files?gameVersion={urllib.parse.quote(mc_minor)}&pageSize=50")
        queries.append(f"/mods/{pid}/files?pageSize=50")

        collected: list[dict] = []
        seen_ids: set[int] = set()
        for q in queries:
            chunk = cf_api_get(q, api_key).get("data", [])
            for f in chunk:
                fid = int(f.get("id", 0))
                if fid and fid not in seen_ids:
                    seen_ids.add(fid)
                    collected.append(f)
            # Dès qu'on a déjà au moins un candidat exploitable par pick_best_cf_file, on s'arrête
            if collected and pick_best_cf_file(collected, mc_version, is_official_api=True) is not None:
                return collected
        return collected

    def resolve_pid(pid: int, fallback_slug: str, preferred_filename: str | None, client_only: bool) -> None:
        if pid in visited_pids:
            return
        visited_pids.add(pid)
        try:
            mod_data = cf_api_get(f"/mods/{pid}", api_key).get("data", {})
            pinned_fid = PINNED_CURSEFORGE_FILES.get(int(pid))
            if pinned_fid:
                best = cf_api_get(f"/mods/{pid}/files/{pinned_fid}", api_key).get("data")
            else:
                files = fetch_candidate_files(pid)
                best = pick_best_cf_file(files, mc_version, preferred_filename=preferred_filename, is_official_api=True)
            if not best:
                if pid in lock_by_pid:
                    print(f"[WARN] Aucun fichier {mc_version}/NeoForge via API pour {fallback_slug} ({pid}) — repli sur cflock.json")
                    resolved_by_pid[pid] = lock_by_pid[pid]
                    return
                unresolved.append({"slug": mod_data.get("slug", fallback_slug), "projectID": pid, "reason": f"No {mc_version}/NeoForge file"})
                return
            slug = mod_data.get("slug", fallback_slug)
            resolved_by_pid[pid] = {
                "projectID": int(pid),
                "fileID": int(best["id"]),
                "slug": slug,
                "title": mod_data.get("name", slug),
                "filename": best.get("fileName", ""),
                "url": mod_data.get("links", {}).get("websiteUrl") or f"https://www.curseforge.com/minecraft/mc-mods/{slug}",
                "required": True,
                "client_only": client_only or slug in CLIENT_ONLY_SLUGS,
            }
            for dep in best.get("dependencies", []):
                if dep.get("relationType") == CF_REL_REQUIRED:
                    dep_pid = int(dep["modId"])
                    if dep_pid not in visited_pids:
                        resolve_pid(dep_pid, f"cf-{dep_pid}", None, False)
        except Exception as e:
            if pid in lock_by_pid:
                print(f"[WARN] Erreur API pour {fallback_slug} ({pid}): {e} — repli sur cflock.json")
                resolved_by_pid[pid] = lock_by_pid[pid]
            else:
                unresolved.append({"slug": fallback_slug, "projectID": pid, "reason": str(e)})

    for t in targets:
        pid = t.get("project_id")
        slug = t["slug"]
        if not pid:
            try:
                search = cf_api_get(
                    f"/mods/search?gameId={CF_GAME_MINECRAFT}&classId={CF_CLASS_MODS}&slug={urllib.parse.quote(slug)}",
                    api_key,
                ).get("data", [])
                if not search:
                    search = cf_api_get(
                        f"/mods/search?gameId={CF_GAME_MINECRAFT}&slug={urllib.parse.quote(slug)}",
                        api_key,
                    ).get("data", [])
                if search:
                    pid = int(search[0]["id"])
            except Exception as e:
                unresolved.append({"slug": slug, "reason": str(e)})
                continue
        if not pid:
            unresolved.append({"slug": slug, "reason": "Not found on CurseForge"})
            continue
        resolve_pid(int(pid), slug, t.get("preferred_filename"), t.get("client_only", False))

    return sorted(resolved_by_pid.values(), key=lambda x: x["projectID"]), unresolved


def resolve_curseforge_cfwidget(
    targets: list[dict],
    mc_version: str,
) -> tuple[list[dict], list[dict]]:
    resolved_by_pid: dict[int, dict] = {}
    unresolved: list[dict] = []

    def resolve_one(t: dict) -> tuple[dict | None, dict | None]:
        slug = t["slug"]
        pid = t.get("project_id")
        query: int | str = int(pid) if pid else slug
        try:
            d = cfwidget_get(query)
            actual_pid = int(d["id"])
            files = d.get("files", [])
            best = pick_best_cf_file(files, mc_version, preferred_filename=t.get("preferred_filename"), is_official_api=False)
            if not best:
                return None, {"slug": slug, "projectID": actual_pid, "reason": f"No {mc_version}/NeoForge file on CFWidget"}
            cf_url = d.get("urls", {}).get("curseforge") or f"https://www.curseforge.com/minecraft/mc-mods/{slug}"
            canonical_slug = cf_url.rstrip("/").split("/")[-1] if "/mc-mods/" in cf_url else slug
            return {
                "projectID": actual_pid,
                "fileID": int(best["id"]),
                "slug": canonical_slug,
                "title": d.get("title", t.get("name", slug)),
                "filename": best.get("name", ""),
                "url": cf_url,
                "required": True,
                "client_only": t.get("client_only", False) or slug in CLIENT_ONLY_SLUGS,
            }, None
        except Exception as e:
            return None, {"slug": slug, "projectID": pid, "reason": str(e)}

    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
        for ok_entry, err_entry in pool.map(resolve_one, targets):
            if ok_entry:
                resolved_by_pid[ok_entry["projectID"]] = ok_entry
            elif err_entry:
                unresolved.append(err_entry)

    return sorted(resolved_by_pid.values(), key=lambda x: x["projectID"]), unresolved


def load_curseforge_from_prism_instance(instance_dir: Path, existing_lock: dict | None) -> tuple[list[dict], list[dict]]:
    index_dir = instance_dir / "mods" / ".index"
    if not index_dir.is_dir():
        raise FileNotFoundError(
            f"Dossier PrismLauncher introuvable : {index_dir} "
            f"(indique le dossier minecraft/ de l'instance PrismLauncher)"
        )

    by_pid: dict[int, dict] = {}
    if existing_lock:
        for entry in existing_lock.get("files", []):
            by_pid[int(entry["projectID"])] = entry

    imported = 0
    skipped_non_cf: list[dict] = []
    for toml_file in sorted(index_dir.glob("*.pw.toml")):
        raw_text = toml_file.read_text(encoding="utf-8")
        if tomllib is not None:
            data = tomllib.loads(raw_text)
        else:
            # Minimal parser for PrismLauncher .pw.toml files on Python < 3.11
            data = {}
            section: list[str] = []
            for line in raw_text.splitlines():
                s = line.strip()
                if not s or s.startswith("#"):
                    continue
                if s.startswith("[") and s.endswith("]"):
                    section = [p.strip() for p in s[1:-1].split(".")]
                    continue
                if "=" in s:
                    k, v = (part.strip() for part in s.split("=", 1))
                    if (v.startswith("'") and v.endswith("'")) or (v.startswith('"') and v.endswith('"')):
                        val: object = v[1:-1]
                    elif v.isdigit():
                        val = int(v)
                    else:
                        val = v
                    target = data
                    for sec in section:
                        target = target.setdefault(sec, {})
                    target[k] = val
        cf_update = data.get("update", {}).get("curseforge")
        if not cf_update:
            skipped_non_cf.append({"slug": toml_file.stem, "reason": "Modrinth-only in Prism .index"})
            continue
        pid = int(cf_update["project-id"])
        fid = int(cf_update["file-id"])
        slug = toml_file.stem
        prev = by_pid.get(pid, {})
        by_pid[pid] = {
            "projectID": pid,
            "fileID": fid,
            "slug": prev.get("slug", slug),
            "title": data.get("name") or prev.get("title", slug),
            "filename": data.get("filename") or prev.get("filename", ""),
            "url": prev.get("url") or f"https://www.curseforge.com/projects/{pid}",
            "required": True,
            "client_only": data.get("side") == "client" or slug in CLIENT_ONLY_SLUGS,
        }
        imported += 1

    print(f"[OK] PrismLauncher importé : {imported} entrée(s) CurseForge depuis {index_dir}")
    return sorted(by_pid.values(), key=lambda x: x["projectID"]), skipped_non_cf


def resolve_or_load_curseforge(
    manifest: dict,
    modrinth_lock: dict,
    cflock_path: Path,
    use_lock: bool,
    write_lock: bool,
    cf_api_key: str | None,
    prism_instance: Path | None,
) -> dict | None:
    existing_lock = json.loads(cflock_path.read_text(encoding="utf-8")) if cflock_path.is_file() else None

    if prism_instance:
        files, skipped = load_curseforge_from_prism_instance(prism_instance, existing_lock)
        if not files:
            raise RuntimeError(f"Aucune entrée CurseForge trouvée dans {prism_instance / 'mods/.index'}.")
        cf_data = {
            "schema": 1,
            "generated_at": datetime.now(timezone.utc).isoformat(),
            "source": "prism_instance",
            "minecraft": manifest["minecraft"],
            "loader": manifest["loader"],
            "loaderVersion": manifest["loaderVersion"],
            "files": files,
            "unresolved": skipped,
        }
        if write_lock:
            cflock_path.write_text(json.dumps(cf_data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
            print(f"[OK] Lockfile CurseForge mis à jour : {cflock_path} ({len(files)} mods)")
        return cf_data

    if use_lock and not write_lock:
        if existing_lock:
            return existing_lock
        return None

    mc_version = manifest["minecraft"]
    targets = collect_cf_targets(manifest, modrinth_lock, existing_cf_lock=existing_lock)
    if cf_api_key:
        source = "curseforge_api"
        files, unresolved = resolve_curseforge_official(targets, mc_version, cf_api_key, existing_lock=existing_lock)
    else:
        source = "cfwidget"
        files, unresolved = resolve_curseforge_cfwidget(targets, mc_version)

    if not files:
        if existing_lock:
            print("[WARN] Résolution CurseForge en ligne impossible, repli sur pack/manifest/cflock.json")
            return existing_lock
        raise RuntimeError(
            f"Aucun mod CurseForge n'a pu être résolu (source={source}). "
            f"Exemples d'erreurs : {unresolved[:3]}. Utilise --use-lock ou --skip-curseforge."
        )

    cf_data = {
        "schema": 1,
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "source": source,
        "minecraft": mc_version,
        "loader": manifest["loader"],
        "loaderVersion": manifest["loaderVersion"],
        "files": files,
        "unresolved": unresolved,
    }
    if write_lock:
        cflock_path.write_text(json.dumps(cf_data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        print(
            f"[OK] Lockfile CurseForge mis à jour : {cflock_path} "
            f"({len(files)} mods via {source}, {len(unresolved)} non résolu(s))"
        )
    return cf_data


def parse_cf_ref(raw: str | None, label: str) -> tuple[int, int] | None:
    if not raw or not raw.strip():
        return None
    parts = raw.strip().split(":")
    if len(parts) != 2 or not parts[0].isdigit() or not parts[1].isdigit():
        raise ValueError(f"Format CurseForge invalide pour {label} : '{raw}' (attendu PROJECT_ID:FILE_ID)")
    return int(parts[0]), int(parts[1])


def manifest_cf_ref(manifest: dict, mod_id: str) -> tuple[int, int] | None:
    for m in manifest.get("mods", []):
        if m.get("id") == mod_id and m.get("curseforge_id") and m.get("curseforge_file_id"):
            return int(m["curseforge_id"]), int(m["curseforge_file_id"])
    return None


def build_curseforge_zip(
    out_path: Path,
    version: str,
    manifest: dict,
    cf_data: dict,
    er_jar: Path,
    rustopt_jar: Path | None,
    er_cf: tuple[int, int] | None = None,
    rustopt_cf: tuple[int, int] | None = None,
    cf_strict: bool = False,
) -> dict:
    cf_files = list(cf_data["files"])
    existing_pids = {int(f["projectID"]) for f in cf_files}
    bundled_custom_jars: list[str] = []

    if er_cf is not None:
        pid, fid = er_cf
        if pid not in existing_pids:
            cf_files.append({
                "projectID": pid,
                "fileID": fid,
                "slug": "entropic-research",
                "title": "Entropic Research",
                "filename": er_jar.name,
                "url": f"https://www.curseforge.com/projects/{pid}",
                "required": True,
            })
            existing_pids.add(pid)
    else:
        bundled_custom_jars.append(er_jar.name)

    if rustopt_cf is not None:
        pid, fid = rustopt_cf
        if pid not in existing_pids:
            cf_files.append({
                "projectID": pid,
                "fileID": fid,
                "slug": "rustopt",
                "title": "RustOpt (Beyond Entropy Edition)",
                "filename": rustopt_jar.name if rustopt_jar else "rustopt.jar",
                "url": f"https://www.curseforge.com/projects/{pid}",
                "required": True,
            })
            existing_pids.add(pid)
    elif rustopt_jar is not None:
        bundled_custom_jars.append(rustopt_jar.name)

    if cf_strict and bundled_custom_jars:
        raise RuntimeError(
            "Mode --cf-strict actif mais des JAR maison seraient embarqués dans overrides/mods/ "
            f"({', '.join(bundled_custom_jars)}). CurseForge refuse les .jar dans overrides/mods/ : "
            "publie d'abord Entropic Research et RustOpt sur CurseForge, puis passe --er-cf PROJECT_ID:FILE_ID "
            "et --rustopt-cf PROJECT_ID:FILE_ID (ou renseigne curseforge_id/curseforge_file_id dans modlist.json)."
        )

    # Garde-fou anti-pack tronqué en mode --cf-strict : vérifie que 100 % des mods de modlist.json sont résolus
    if cf_strict:
        unresolved_cf = cf_data.get("unresolved") or []
        if unresolved_cf:
            sample = ", ".join(f"{u.get('slug', u.get('projectID'))} ({u.get('reason')})" for u in unresolved_cf[:10])
            raise RuntimeError(
                f"Mode --cf-strict : {len(unresolved_cf)} mod(s) CurseForge non résolu(s) — publication bloquée "
                f"pour éviter un modpack incomplet ! Exemples : {sample}"
            )
        missing_manifest_mods = []
        for mod in manifest.get("mods", []):
            if mod.get("status") == "local":
                continue
            slug = mod.get("slug", "")
            expected_pid = mod.get("curseforge_id") or CURSEFORGE_PROJECT_IDS.get(slug)
            if expected_pid and int(expected_pid) not in existing_pids:
                missing_manifest_mods.append(f"{mod.get('id', slug)} (projectID={expected_pid})")
        if missing_manifest_mods:
            raise RuntimeError(
                f"Mode --cf-strict : {len(missing_manifest_mods)} mod(s) de modlist.json absent(s) du manifest CurseForge : "
                f"{', '.join(missing_manifest_mods[:10])}"
            )

    cf_manifest = {
        "minecraft": {
            "version": manifest["minecraft"],
            "modLoaders": [
                {
                    "id": f"{manifest['loader']}-{manifest['loaderVersion']}",
                    "primary": True,
                }
            ],
        },
        "manifestType": "minecraftModpack",
        "manifestVersion": 1,
        "name": manifest["name"],
        "version": version,
        "author": "Beyond Entropy",
        "files": [
            {
                "projectID": int(f["projectID"]),
                "fileID": int(f["fileID"]),
                "required": bool(f.get("required", True)),
            }
            for f in cf_files
        ],
        "overrides": "overrides",
    }

    sorted_for_html = sorted(cf_files, key=lambda x: str(x.get("title", x["slug"])).lower())
    html_lines = ["<ul>"]
    for f in sorted_for_html:
        url = html.escape(f.get("url") or f"https://www.curseforge.com/projects/{f['projectID']}", quote=True)
        title = html.escape(str(f.get("title") or f["slug"]))
        html_lines.append(f'<li><a href="{url}">{title}</a></li>')
    html_lines.append("</ul>")
    modlist_html = "\n".join(html_lines) + "\n"

    override_count = 0
    with zipfile.ZipFile(out_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        zf.writestr("manifest.json", json.dumps(cf_manifest, indent=2, ensure_ascii=False) + "\n")
        zf.writestr("modlist.html", modlist_html)

        if er_cf is None:
            zf.write(er_jar, f"overrides/mods/{er_jar.name}")
            override_count += 1
        if rustopt_cf is None and rustopt_jar is not None:
            zf.write(rustopt_jar, f"overrides/mods/{rustopt_jar.name}")
            override_count += 1

        for folder in ("config", "defaultconfigs", "kubejs"):
            src = REPO_ROOT / "pack" / folder
            if src.exists():
                override_count += add_dir_to_zip(zf, src, f"overrides/{folder}")

    return {
        "path": out_path,
        "cf_files": len(cf_manifest["files"]),
        "overrides": override_count,
        "bundled_custom_jars": bundled_custom_jars,
        "publish_ready": len(bundled_custom_jars) == 0,
        "source": cf_data.get("source", "cflock"),
        "sha256": sha256_file(out_path),
    }


def write_report(
    report_path: Path,
    version: str,
    manifest: dict,
    lock_data: dict,
    mrpack_info: dict,
    server_info: dict,
    cf_info: dict | None,
    cf_data: dict | None,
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
    ]
    if cf_info:
        cf_mode = (
            "PRÊT PUBLICATION CURSEFORGE (0 .jar dans overrides/mods/)"
            if cf_info.get("publish_ready")
            else f"import local uniquement ({', '.join(cf_info.get('bundled_custom_jars', []))} dans overrides/mods/)"
        )
        lines.append(
            f"- **Client CurseForge `.zip`** : `{cf_info['path'].name}` "
            f"({cf_info['cf_files']} mods via `{cf_info['source']}`, {cf_mode}, `sha256: {cf_info['sha256']}`)"
        )
    lines.extend([
        f"- **Serveur `.zip`** : `{server_info['path'].name}` (`sha256: {server_info['sha256']}`)",
        "",
        f"## Mods Modrinth résolus ({len(lock_data['modrinth_files'])})",
        "",
        "| Mod | Version | Client | Serveur |",
        "|---|---|---:|---:|",
    ])
    for f in lock_data["modrinth_files"]:
        lines.append(
            f"| {f.get('title', f['slug'])} (`{f['slug']}`) | `{f.get('version_number', '')}` "
            f"| {f['env']['client']} | {f['env']['server']} |"
        )
    if lock_data["curseforge_manual"]:
        lines.extend(["", f"## Mods CurseForge-only (non présents sur Modrinth : {len(lock_data['curseforge_manual'])})", ""])
        for m in lock_data["curseforge_manual"]:
            lines.append(f"- **{m['name']}** — https://www.curseforge.com/minecraft/mc-mods/{m['slug']}")
    if cf_data and cf_data.get("files"):
        lines.extend([
            "",
            f"## Export CurseForge `.zip` — Mods résolus ({len(cf_data['files'])})",
            "",
            "| Mod | Project ID | File ID | Fichier |",
            "|---|---:|---:|---|",
        ])
        for f in sorted(cf_data["files"], key=lambda x: str(x.get("title", x["slug"])).lower()):
            lines.append(
                f"| [{f.get('title', f['slug'])}]({f.get('url', '')}) "
                f"| `{f['projectID']}` | `{f['fileID']}` | `{f.get('filename', '')}` |"
            )
        if cf_data.get("unresolved"):
            lines.extend(["", "## Mods CurseForge non résolus", ""])
            for u in cf_data["unresolved"]:
                lines.append(f"- `{u.get('slug', u.get('projectID'))}` : {u.get('reason')}")
    if lock_data.get("unresolved"):
        lines.extend(["", "## Mods Modrinth non résolus", ""])
        for u in lock_data["unresolved"]:
            lines.append(f"- `{u['slug']}` : {u['reason']}")
    report_path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Exporte Beyond Entropy en .mrpack universel + CurseForge .zip + pack serveur dédié."
    )
    parser.add_argument("--output-dir", default=str(REPO_ROOT / "dist"), help="Dossier de sortie (défaut: dist/)")
    parser.add_argument("--er-jar", help="Chemin explicite vers entropic_research-*.jar")
    parser.add_argument("--rustopt-jar", help="Chemin explicite vers rustopt-*.jar (recommandé : JAR universel 6-OS)")
    parser.add_argument("--curseforge-dir", help="Dossier optionnel contenant les JAR CurseForge-only à embarquer dans .mrpack/serveur (bêta privée)")
    parser.add_argument("--lock", action="store_true", help="Écrire/mettre à jour pack/manifest/modlock.json et pack/manifest/cflock.json")
    parser.add_argument("--lock-cf", action="store_true", help="Écrire/mettre à jour uniquement pack/manifest/cflock.json")
    parser.add_argument("--use-lock", action="store_true", help="Lire les versions verrouillées depuis modlock.json / cflock.json (hors-ligne)")
    parser.add_argument("--cf-api-key", default=os.environ.get("CURSEFORGE_API_KEY"), help="Clé API CurseForge Core v1 (ou variable CURSEFORGE_API_KEY)")
    parser.add_argument("--from-prism-instance", help="Importer les IDs CurseForge depuis un dossier minecraft/ d'instance PrismLauncher (.index/*.pw.toml)")
    parser.add_argument("--skip-modrinth", action="store_true", help="Ne pas interroger Modrinth (export squelette overrides + mods maison uniquement)")
    parser.add_argument("--skip-curseforge", action="store_true", help="Ne pas générer l'archive CurseForge .zip")
    parser.add_argument("--er-cf", help="Référence CurseForge Entropic Research au format PROJECT_ID:FILE_ID (l'exclut d'overrides/mods/)")
    parser.add_argument("--rustopt-cf", help="Référence CurseForge RustOpt au format PROJECT_ID:FILE_ID (l'exclut d'overrides/mods/)")
    parser.add_argument("--cf-strict", action="store_true", help="Échouer si le .zip CurseForge contient un .jar dans overrides/mods/ (obligatoire pour publication publique CurseForge)")
    parser.add_argument("--require-universal", action="store_true", help="Échouer si RustOpt n'embarque pas les 6 natifs multi-OS")
    args = parser.parse_args()

    manifest = json.loads((REPO_ROOT / "pack/manifest/modlist.json").read_text(encoding="utf-8"))
    version = (REPO_ROOT / "VERSION").read_text(encoding="utf-8").strip() or manifest["version"]
    lock_path = REPO_ROOT / "pack/manifest/modlock.json"
    cflock_path = REPO_ROOT / "pack/manifest/cflock.json"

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

    cf_data: dict | None = None
    if not args.skip_curseforge:
        prism_dir = Path(args.from_prism_instance).expanduser().resolve() if args.from_prism_instance else None
        cf_data = resolve_or_load_curseforge(
            manifest=manifest,
            modrinth_lock=lock_data,
            cflock_path=cflock_path,
            use_lock=args.use_lock,
            write_lock=(args.lock or args.lock_cf),
            cf_api_key=args.cf_api_key,
            prism_instance=prism_dir,
        )

    out_dir = Path(args.output_dir).expanduser().resolve()
    out_dir.mkdir(parents=True, exist_ok=True)
    cf_dir = Path(args.curseforge_dir).expanduser().resolve() if args.curseforge_dir else None

    mrpack_path = out_dir / f"Beyond-Entropy-{version}.mrpack"
    cf_zip_path = out_dir / f"Beyond-Entropy-{version}-curseforge.zip"
    server_path = out_dir / f"Beyond-Entropy-{version}-server.zip"
    report_path = out_dir / f"Beyond-Entropy-{version}-export-report.md"

    er_cf = parse_cf_ref(args.er_cf, "--er-cf") or manifest_cf_ref(manifest, "entropic_research")
    rustopt_cf = parse_cf_ref(args.rustopt_cf, "--rustopt-cf") or manifest_cf_ref(manifest, "rustopt")

    mrpack_info = build_mrpack(mrpack_path, version, manifest, lock_data, er_jar, rustopt_jar, cf_dir)
    cf_info = (
        build_curseforge_zip(
            cf_zip_path, version, manifest, cf_data, er_jar, rustopt_jar,
            er_cf=er_cf, rustopt_cf=rustopt_cf, cf_strict=args.cf_strict,
        )
        if cf_data and cf_data.get("files")
        else None
    )
    server_info = build_server_pack(server_path, version, manifest, lock_data, er_jar, rustopt_jar, cf_dir)
    write_report(
        report_path, version, manifest, lock_data, mrpack_info, server_info, cf_info, cf_data, er_jar, rustopt_jar, rustopt_natives
    )

    print(f"[OK] Client .mrpack     : {mrpack_path} ({mrpack_info['modrinth_files']} mods Modrinth + {mrpack_info['overrides']} overrides)")
    if cf_info:
        cf_status = "prêt publication CurseForge" if cf_info["publish_ready"] else "import local — overrides/mods contient JAR maison"
        print(
            f"[OK] Client CF .zip     : {cf_zip_path} "
            f"({cf_info['cf_files']} mods CurseForge via {cf_info['source']} + {cf_info['overrides']} overrides, {cf_status})"
        )
    print(f"[OK] Serveur .zip       : {server_path} ({server_info['server_modrinth_files']} mods serveur Modrinth, {server_info['server_cf_manual']} CF-only)")
    print(f"[OK] Rapport            : {report_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
