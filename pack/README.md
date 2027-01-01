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

## Vérifier la progression intermods du T0 au T12

Depuis la racine du dépôt, avec Python 3.11+ et Node.js 20+ :

```bash
python3 pack/scripts/validate-pack.py --intermod-report build/intermod-report.json
python3 pack/scripts/test_intermod.py
```

Le validateur cherche les JAR dans `pack/mods`, puis dans `~/.local/share/PrismLauncher/instances/Beyond Entropy/minecraft/mods`. Pour cette instance Linux, il cherche aussi les bibliothèques vanilla et NeoForge dans PrismLauncher. Pour une autre installation, indiquer les chemins explicitement.

```bash
python3 pack/scripts/validate-pack.py \
  --mods-dir "/chemin/instance/minecraft/mods" \
  --vanilla-jar "/chemin/minecraft-1.21.1-client.jar" \
  --neoforge-jar "/chemin/neoforge-21.1.268-universal.jar" \
  --intermod-report build/intermod-report.json --strict-intermod
```

Le mode normal prévient en cas de problème intermods. Avec `--strict-intermod`, un objectif bloqué ou trop tôt donne le code de sortie 1, y compris pour les quêtes optionnelles. Les inconnues seules ne font pas échouer la commande. Sans JAR, la CI conserve les contrôles historiques et exécute les tests sur JAR synthétique. Une demande explicite de rapport ou de contrôle strict exige des JAR.

### Lire les résultats

Le contrôle porte sur les tâches de collecte des chapitres numérotés. Dans le JSON, `summary` compte ces objectifs par palier et `goals` indique l'identifiant de quête, le statut, le chemin du diagnostic et les recettes concernées. `campaign` identifie les prérequis transitifs de la fin 0C09 et la fin elle-même. Une seule cause peut affecter de nombreuses tâches. Le rapport fournit un chemin témoin par tâche, parmi les alternatives évaluées.

| Statut | Interprétation dans le modèle |
|---|---|
| `reachable` | Au moins une voie issue des sources déclarées atteint l'objet à temps. |
| `unknown` | Une voie possible dépend d'une source, d'un ingrédient ou d'une condition non vérifiés. |
| `late` | Même avec les sources inconnues disponibles, le premier palier possible dépasse le chapitre. |
| `blocked` | Aucune voie trouvée, même en accordant les sources inconnues. Examiner la fin de `path`, en particulier `cycle`, `no_source` ou `lost_producer`. |

Le calcul part du [profil Skyblock](scripts/skyblock-sources.json). Les objets d'une même liste d'alternatives sont interchangeables. Tous les groupes d'une recette doivent être satisfaits. Le premier palier accessible est le minimum sur les voies de production du maximum des paliers de leurs prérequis. Une boucle sans amorce ne suffit jamais à produire sa première unité. Le calcul est répété avec les feuilles inconnues disponibles dès le départ pour distinguer l'incertitude d'un blocage.

Pour tester une hypothèse sans modifier le pack, copier le profil et passer `--sources autre-profil.json`. Les clés `sources` regroupent les ressources de départ ou supposées accessibles par palier, y compris les butins courants. Les `floors` sont des bornes de conception, sans création d'objet. Les `routes` représentent les procédés hors JSON et acceptent un champ `tier` facultatif. Dans `inputs`, une liste imbriquée représente des alternatives. Les objets `restricted` ne sont jamais offerts par la passe optimiste. Les fluides et produits chimiques portent les préfixes `fluid:` et `chemical:`.

### Limites

Les JAR fournissent leurs données JSON en lecture seule. Les recettes ER et les scripts KubeJS viennent du dépôt. Le profil KubeJS complet est simulé, tous les tests `isLoaded` et `Item.exists` renvoient vrai. Les conditions de présence NeoForge utilisent le manifeste. Les JAR peuvent différer de la distribution publiée, voir `unmatched_cflock_files`. Le moteur couvre notamment les grilles, les tags imbriqués, les machines ER, AE2, Mekanism, Ad Astra, Botania, Ars Nouveau, Powah et Avaritia. Les types ignorés, conditions non résolues et feuilles inconnues sont inventoriés dans `skipped`, `conditional` et `unknown_inputs`.

Les quantités, la consommation de catalyseurs, l'énergie, les probabilités, les mondes, les composants d'objets, les recettes dynamiques, les récompenses et les méthodes d'accès aux créatures ne sont pas simulés intégralement. Les chapitres annexes et les advancements ne sont pas des verrous de fabrication. Confirmer les diagnostics dans le gestionnaire de recettes du serveur ou en survie, en particulier après une unification KubeJS.
