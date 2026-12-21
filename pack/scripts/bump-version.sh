#!/usr/bin/env bash
set -euo pipefail

# Met à jour de façon atomique la version SemVer dans tout le monorepo :
#   VERSION, mod/gradle.properties, pack/manifest/modlist.json, pack/scripts/download-mods.py
#
# Usage :
#   ./pack/scripts/bump-version.sh 0.1.1

if [ "$#" -ne 1 ]; then
    echo "Usage: $0 <MAJOR.MINOR.PATCH>" >&2
    exit 1
fi

NEW_VER="$1"
if ! [[ "$NEW_VER" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.-]+)?$ ]]; then
    echo "Erreur : format SemVer invalide '$NEW_VER' (attendu ex. 0.1.1)" >&2
    exit 1
fi

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
OLD_VER="$(tr -d '[:space:]' < "$REPO_ROOT/VERSION")"

printf '%s\n' "$NEW_VER" > "$REPO_ROOT/VERSION"
sed -i -E "s/^mod_version=.*/mod_version=$NEW_VER/" "$REPO_ROOT/mod/gradle.properties"
sed -i -E "s/\"version\": \"[^\"]+\"/\"version\": \"$NEW_VER\"/" "$REPO_ROOT/pack/manifest/modlist.json"
sed -i -E "s|entropic_research-[^\"]+\.jar|entropic_research-$NEW_VER.jar|" "$REPO_ROOT/pack/manifest/modlist.json"
sed -i -E "s|BeyondEntropyModpack/[^ ]+|BeyondEntropyModpack/$NEW_VER|" "$REPO_ROOT/pack/scripts/download-mods.py"

echo "[OK] Version incrémentée : v$OLD_VER -> v$NEW_VER"
echo "Pense à ajouter une section '## [$NEW_VER]' dans CHANGELOG.md et à recompiler : ./mod/gradlew -p mod build"
