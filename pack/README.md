# Beyond Entropy — Modpack (Minecraft 1.21.1 · NeoForge `21.1.268`)

Ce dossier contient tous les fichiers versionnés du modpack (configs, quêtes FTB Quests, scripts & traductions KubeJS, manifeste).

## Langues supportées (bilingue natif EN + FR)

- **FTB Quests (1.21.1 natif)** : `config/ftbquests/quests/lang/en_us.snbt` et `fr_fr.snbt`
- **KubeJS (tooltips & textes pack)** : `kubejs/assets/beyond_entropy/lang/en_us.json` et `fr_fr.json`

## Installation rapide dans PrismLauncher

Les chemins ci-dessous sont ceux de Linux. Sur macOS, remplace `$HOME/.local/share/PrismLauncher` par `$HOME/Library/Application Support/PrismLauncher`.

1. Crée une instance **Minecraft `1.21.1`** + **NeoForge `21.1.268`** nommée `Beyond Entropy` (Java 21, 6–8 Go RAM).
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

## Export universel (Client `.mrpack` + Serveur dédié multi-OS)

- **Via GitHub Actions (recommandé, 100 % universel 6 plateformes)** : lance le workflow [export-modpack.yml](../.github/workflows/export-modpack.yml) depuis l'onglet **Actions** (ou pousse un tag `v*`). Il compile *Entropic Research* (avec les GameTests), assemble le JAR universel 6-OS de *RustOpt* (Windows, Linux, macOS × `x86_64` & `ARM64`), valide le pack et publie l'artifact `beyond-entropy-universal-export` contenant :
  - `Beyond-Entropy-<version>.mrpack` (importable dans **PrismLauncher**, **Modrinth App**, **ATLauncher**, **MultiMC**)
  - `Beyond-Entropy-<version>-server.zip` (serveur dédié clé en main avec `server.properties` Skyblock, `start.sh`, `start.bat`, `user_jvm_args.txt` et `install-server-mods.py`)
  - `modlock.json` et le rapport d'export complet.
- **En local** :
  ```bash
  # Résout Modrinth, met à jour pack/manifest/modlock.json et génère dist/ :
  ./pack/scripts/export-pack.py --lock

  # Export hors-ligne reproductible depuis le lockfile :
  ./pack/scripts/export-pack.py --use-lock

  # Bêta privée incluant des JAR CurseForge locaux :
  ./pack/scripts/export-pack.py --use-lock --curseforge-dir /chemin/vers/cf-jars
  ```
