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

## Export universel (Client `.mrpack` + Client CurseForge `.zip` + Serveur dédié multi-OS)

- **Via GitHub Actions (recommandé, 100 % universel 6 plateformes)** : lance le workflow [export-modpack.yml](../.github/workflows/export-modpack.yml) depuis l'onglet **Actions** (ou pousse un tag `v*`). Il compile *Entropic Research* (avec les GameTests), assemble le JAR universel 6-OS de *RustOpt* (Windows, Linux, macOS × `x86_64` & `ARM64`), valide le pack et publie l'artifact `beyond-entropy-universal-export` contenant :
  - `Beyond-Entropy-<version>-curseforge.zip` — **format CurseForge v1 (`manifest.json` + `modlist.html` + `overrides/`)** importable en 1 clic dans **CurseForge App**, **PrismLauncher**, **ATLauncher** et **GDLauncher** : télécharge légalement **100 % des mods** (y compris FTB Quests, Botania Revived, Powah!, ExtendedAE, OmniSequence, Cataclysm, etc.) et embarque *Entropic Research* + *RustOpt* universel 6-OS.
  - `Beyond-Entropy-<version>.mrpack` — format ouvert Modrinth v1 importable dans **PrismLauncher**, **Modrinth App**, **ATLauncher** et **MultiMC**.
  - `Beyond-Entropy-<version>-server.zip` — serveur dédié clé en main avec `server.properties` Skyblock, `start.sh`, `start.bat`, `user_jvm_args.txt` et `install-server-mods.py`.
  - `modlock.json`, `cflock.json` et le rapport d'export complet.
  - *(Optionnel)* Configure le secret GitHub `CURSEFORGE_API_KEY` pour passer par l'API CurseForge Core v1 avec résolution récursive des dépendances (sans secret, l'export résout automatiquement via CFWidget et le lockfile `pack/manifest/cflock.json`).
- **En local** :
  ```bash
  # Résout Modrinth + CurseForge, met à jour modlock.json + cflock.json et génère dist/ :
  ./pack/scripts/export-pack.py --lock

  # Export 100 % hors-ligne reproductible depuis les lockfiles :
  ./pack/scripts/export-pack.py --use-lock

  # Importer les projectID/fileID CurseForge depuis une instance PrismLauncher (sans clé API) :
  ./pack/scripts/export-pack.py --use-lock --from-prism-instance "/chemin/vers/minecraft" --lock-cf

  # Bêta privée .mrpack / serveur incluant des JAR CurseForge locaux :
  ./pack/scripts/export-pack.py --use-lock --curseforge-dir /chemin/vers/cf-jars
  ```
