# Beyond Entropy — Modpack (Minecraft 1.21.1 · NeoForge `21.1.268`)

Ce dossier contient tous les fichiers versionnés du modpack (configs, quêtes FTB Quests, scripts & traductions KubeJS, manifeste).

## Langues supportées (bilingue natif EN + FR)

- **FTB Quests (1.21.1 natif)** : `config/ftbquests/quests/lang/en_us.snbt` et `fr_fr.snbt`
- **KubeJS (tooltips & textes pack)** : `kubejs/assets/beyond_entropy/lang/en_us.json` et `fr_fr.json`

## Installation rapide dans PrismLauncher

1. Crée une instance **Minecraft `1.21.1`** + **NeoForge `21.1.268`** nommée `Beyond Entropy` (Java 21, 4–6 Go RAM).
2. Télécharge automatiquement **tous les mods Modrinth + toutes leurs dépendances** et synchronise *Entropic Research* + KubeJS + FTB Quests en une commande :
   ```bash
   ./pack/scripts/download-mods.py "$HOME/.local/share/PrismLauncher/instances/Beyond Entropy/minecraft"
   ```
   *(Ajoute `--wave1` pour ne télécharger que le noyau T0.)*
3. Le script t'affiche à la fin la courte liste des quelques mods **CurseForge-only** (`FTB Quests`, `Botania Revived`, `Powah`, etc.) à cocher dans PrismLauncher → **Télécharger des mods → CurseForge**.
4. Après chaque rebuild du mod (`./mod/gradlew -p mod build`) ou modif dans `pack/`, relance simplement :
   ```bash
   ./pack/scripts/sync-mod.sh "$HOME/.local/share/PrismLauncher/instances/Beyond Entropy/minecraft"
   ```
