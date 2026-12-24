#!/usr/bin/env bash
set -euo pipefail

# Synchronise le mod compilé Entropic Research + configs/kubejs/FTB Quests du repo
# vers une instance Minecraft 1.21.1 NeoForge (ex. PrismLauncher, Modrinth, serveur dédié).
#
# Usage :
#   ./pack/scripts/sync-mod.sh /chemin/vers/instance/minecraft

if [ "$#" -ne 1 ]; then
    echo "Usage: $0 <dossier-minecraft-de-l-instance>" >&2
    exit 1
fi

INSTANCE_DIR="$1"
if [ -d "$INSTANCE_DIR/minecraft" ] && [ -f "$INSTANCE_DIR/mmc-pack.json" ]; then
    INSTANCE_DIR="$INSTANCE_DIR/minecraft"
elif [ -d "$INSTANCE_DIR/.minecraft" ] && [ -f "$INSTANCE_DIR/mmc-pack.json" ]; then
    INSTANCE_DIR="$INSTANCE_DIR/.minecraft"
fi
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
MOD_JAR="$(ls -t "$REPO_ROOT"/mod/build/libs/entropic_research-*.jar 2>/dev/null | head -n 1 || true)"
RUSTOPT_JAR="$(ls -t "$REPO_ROOT"/rustopt/build/libs/rustopt-*.jar 2>/dev/null | head -n 1 || true)"

if [ -z "$MOD_JAR" ]; then
    echo "Erreur : aucun jar trouvé dans mod/build/libs/. Lance d'abord : ./mod/gradlew -p mod build" >&2
    exit 1
fi

mkdir -p "$INSTANCE_DIR/mods" "$INSTANCE_DIR/config" "$INSTANCE_DIR/defaultconfigs" "$INSTANCE_DIR/kubejs"

rm -f "$INSTANCE_DIR"/mods/entropic_research-*.jar
cp "$MOD_JAR" "$INSTANCE_DIR/mods/"
echo "[OK] Mod copié : $(basename "$MOD_JAR")"

if [ -n "$RUSTOPT_JAR" ]; then
    rm -f "$INSTANCE_DIR"/mods/rustopt-*.jar
    cp "$RUSTOPT_JAR" "$INSTANCE_DIR/mods/"
    echo "[OK] Mod copié : $(basename "$RUSTOPT_JAR")"
else
    echo "[WARN] Aucun jar trouvé dans rustopt/build/libs/ (optionnel : ./rustopt/gradlew -p rustopt build)"
fi

cp -r "$REPO_ROOT"/pack/kubejs/. "$INSTANCE_DIR/kubejs/"
echo "[OK] KubeJS synchronisé (scripts + langues EN/FR)"

cp -r "$REPO_ROOT"/pack/config/. "$INSTANCE_DIR/config/"
echo "[OK] Configs & FTB Quests synchronisés"

cp -r "$REPO_ROOT"/pack/defaultconfigs/. "$INSTANCE_DIR/defaultconfigs/"
echo "[OK] Defaultconfigs synchronisés"

echo "Synchronisation terminée vers : $INSTANCE_DIR"
