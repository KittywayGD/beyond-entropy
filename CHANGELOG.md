# Changelog — Beyond Entropy

Toutes les évolutions notables du mod **Entropic Research** et du modpack **Beyond Entropy** sont consignées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et [Semantic Versioning](https://semver.org/lang/fr/) (`MAJOR.MINOR.PATCH`).

## [0.4.4] - 2027-01-01

### Ajouté
- **Refonte complète du guide AE2 — « Applied Energistics 2 — Step-by-Step » (`ae2_networks.snbt`, EN/FR)** : parcours débutant numéroté **Étapes 1 → 11** expliquant tout de zéro (Skyblock sans météorites, Charger/Fluix, Inscriber, Énergie/Controller/Canaux, règle des 63 types & Bytes vs Types, Bus & Priorités Drawers, Cell Workbench/IO Port, Crafting vs Processing Patterns, Crafting CPUs, Molecular Assemblers, automatisation machine en 3 étapes + Blocking Mode, Câbles denses & P2P Tunnels en 4 étapes) + 5 nouvelles quêtes couvrant les exclusivités Beyond Entropy, **Ars Énergistique**, **Applied Botanical Machinery**, **Cable Facades** et la **MEGA Radioactive Chemical Cell** (avec rappel obligatoire du partitionnement Slot 1).
- **Nouveaux mods & intégrations (`modlist.json`, `10_expert`, `11_expert`)** : **Applied Mekanistics**, **MEGA Cells** (`spentNuclearWasteAllowed = true` dès le T6), **Mekanism Extras** (T7–T10), **ME Requester**, **Ars Énergistique**, **Applied Botanical Machinery**, **Cable Facades**, **Cellule ME Infinie de Matter Balls** (`beyond_entropy:infinity_matter_ball_cell`).
- **Entropic Research `0.4.4` — Écosystème AE2, Multiblocks & Skyblock** :
  - **Analyseur d'arbre de craft ME (`me_crafting_tree_analyzer`)** : arbre interactif zoomable des dépendances AE2 depuis `CraftConfirmScreen`.
  - **Solveur DAG topologique `O(|V|+|E|)` (`AE2FastCraftingHelper`)** : accélération majeure du calcul des grands arbres d'autocrafting AE2.
  - **Constructeur de multiblocks lié au réseau AE2 (`AE2BuilderBridge`)** : pioche les blocs dans AE2, auto-lance le craft des blocs manquants et renvoie tout au démontage + previews EMI 3D pour les multiblocks Mekanism.
  - **Automatisation directe Enchanting Apparatus (`ArsApparatusAutomationBridge`)** : compatible directement avec les Pattern Providers AE2.
  - **Flux Dust en Skyblock sans Bedrock (`FluxObsidianCrushCompat`)** : permet d'écraser de la Redstone entre deux blocs d'**Obsidienne** (1 bloc d'air au milieu, clic gauche sur l'Obsidienne du haut) pour produire de la `fluxnetworks:flux_dust`, avec tooltip bilingue EN/FR et mise à jour de la quête Flux Networks.
- **Analyseur de softlocks inter-mods (`pack/scripts/intermod.py`, `test_intermod.py`, CI)** : vérifie l'accessibilité multi-mods des recettes et objectifs de quêtes directement depuis les JARs.

### Corrigé
- **Softlock d'unification Ad Astra (`00_unification.js`)** : ajoute `replaceInput` pour convertir les entrées codées en dur `ad_astra:iron_rod` → `#c:rods/iron` et `ad_astra:steel_rod` → `#c:rods/steel` (31 recettes Ad Astra débloquées, `0` objectif bloqué dans l'analyseur inter-mods).
- **Compatibilité `export-pack.py` Python 3.10+** : repli propre sans `tomllib` et passage des workflows GitHub Actions sur Python `3.12`.

## [0.4.3] - 2026-12-29

### Ajouté
- **Compatibilité AE2 — Sorties secondaires craftables (`AE2SecondaryOutputsMixin`)** : dans les patterns de traitement AE2 / ExtendedAE / AdvancedAE à 2+ sorties, toutes les sorties distinctes du pattern sont désormais enregistrées comme craftables dans le réseau ME et peuvent être commandées directement depuis le terminal.
- **Cobblegen Galore Skyblock (`07_skyblock_loop.js`)** : restauration et enrichissement des recettes `cobblegengalore:blockgen` pour générer automatiquement **Gravier**, **Sable**, **Poussière broyée (`crushed_dust`)**, **Terre**, **Soul Sand**, **Argile** et **End Stone** en plaçant le bloc modificateur sous le générateur.
- **Lave renouvelable early game T0–T2 (`07_skyblock_loop.js`)** : 5 voies complémentaires — craft T0 anti-softlock (`4× Cobblestone + 4× Charbon + 1× Seau`), craft T0 rapide (`4× Cobblestone + 1× Blaze Powder + 1× Seau`), **Pointed Dripstone ×4** craftable (`2× Cobblestone + 1× Gravier`) pour fermes à chaudrons, fusion en **Haut-Fourneau T1** (`4× Cobblestone + 1× Seau`, `900 °C`) et production fluide continue sans seau en **Réacteur chimique** (`4× Cobblestone → 1 000 mB de Lave`).

## [0.4.2] - 2026-12-29

### Corrigé
- **Export CurseForge complet avec `CURSEFORGE_API_KEY` (`pack/scripts/export-pack.py`)** : ajout de tous les `projectID` CurseForge canoniques dans `CURSEFORGE_PROJECT_IDS`, repli automatique sur `1.21` quand l'API CurseForge ne renvoie aucun fichier taggé `1.21.1`, retries HTTP 429/5xx, repli de secours sur `cflock.json`, et **garde-fou bloquant en mode `--cf-strict`** interdisant la publication si un seul mod de `modlist.json` manque dans le `manifest.json` CurseForge. Corrige l'absence des ~35 mods (KubeJS, Mekanism, Powah, Productive Bees, Ars Nouveau, Functional Storage, Jade, Trash Cans, etc.) dans l'archive CurseForge `0.4.1`.
- **Entropic Research `0.4.2` — Priorité des recettes de plus haut tier sur les 15 multiblocks** : sélectionne systématiquement la recette de plus haut `StructuralTier` / `tier`, puis la plus spécifique (catalyseur, nombre d'entrées, quantités, température min), vérifié par 26/26 GameTests.

## [0.4.1] - 2026-12-29

### Corrigé
- **Priorité des recettes de plus haut tier sur les 15 multiblocks** : lorsque plusieurs recettes correspondent aux mêmes entrées (ex. `blast_furnace/direct_steel_t3` vs `blast_furnace/cast_iron_ingot`), les contrôleurs sélectionnent désormais systématiquement la recette de **plus haut tier** (`StructuralTier` / `tier`), puis la plus spécifique (catalyseur, nombre d'entrées items/fluides, quantités totales, température minimale), avec réinitialisation propre de la progression si la recette active change (vérifié par le GameTest `blastFurnacePrefersHighestTierRecipeWhenOverlapping`, 26/26 tests réussis).

### Modifié
- **Release de synchronisation CurseForge (`0.4.1`)** : republie proprement **Entropic Research 0.4.1** et le modpack **Beyond Entropy v0.4.1** (avec Server Pack) incluant l'ensemble de l'overhaul 14 multiblocks zéro bloc flottant, **Rechiseled + Fusion**, le correctif **Trash Cans** (`supermartijn642configlib 1.1.8`) et les quêtes **Productive Bees Skyblock / Bee-Tree**.
- **Pipeline de publication CurseForge (`publish-curseforge.py`)** : affichage en temps réel (logs non bufferisés) et diagnostic explicite des statuts d'approbation CurseForge Core API.

## [0.4.0] - 2026-12-29

### Ajouté
- **Refonte complète de 14 multiblocks Entropic Research (`BE-ER-Multiblock-Overhaul`) — Blast Furnace 3×3×3 conservé à l'identique** :
  - **Moteur sparse & protection des chunks** : `MultiblockPattern` compile désormais uniquement les cellules obligatoires (coût `O(blocs réels)` au lieu de parcourir l'enveloppe), ajoute des ancres sémantiques (`center`, `injector`, `satellite`, `obelisk`, `magnet`, `lens`, `spire_base`/`spire_tip`), une bounding box réelle pivotée (`computeRenderBounds`), le cache des ports dans `AbstractMultiblockControllerBlockEntity`, un diagnostic dédié `CHUNKS_UNLOADED` qui met en pause sans déformer ni rien perdre si un chunk est déchargé, la rétrocompatibilité `LEGACY_PATTERN` pour les sauvegardes existantes, et un budget de pose progressif jusqu'à 4 096 blocs en Créatif / Démontage dans `MultiblockBuilderItem` avec affichage de l'emprise `L×H×P`.
  - **Source unique de vérité EMI 3D ↔ Constructeur** : toutes les previews 3D EMI sont générées directement depuis `MultiblockBlueprints`.
  - **Architecture 100 % ancrée / zéro bloc flottant** : tous les multiblocks mid-game et endgame (P0, P1, P2) sont intégralement connectés face-à-face au sol et au contrôleur via des chaussées, contreforts, colonnes axiales vitrées, arches en escalier 6-connectées (`steppedLine` / `octagonOutline6XZ`) et fondations continues — garanti mathématiquement par un GameTest BFS 6-voisins (`allMultiblocksHaveZeroFloatingBlocks`, 25/25 tests réussis) sur les 15 multiblocks.
  - **P0 Endgame** : **Transfinite Assembler** (`31×19×31`), **Quantum Stabilizer** (`31×37×31`), **Entropy Reverser** (`65×49×65`).
  - **P1 Monumentaux** : **Particle Accelerator** (`31×7×31`, synchrotron creux à cour centrale libre), **Exotic Matter Forge** (`19×23×19`), **Draconic Fusion Chamber** (`21×27×33`, cathédrale gothique).
  - **P2 Early/Mid** : **Distillation Tower** (`5×9×5`), **Petrochemical Complex** (`11×7×7`), **Cleanroom** (`9×4×7`), **Photolithography Unit** (`7×7×11`), **Convergence Chamber** (`11×9×11`), **Cryogenic Plant** (`13×7×9`), **Plasma Synthesizer** (`11×13×11`), **Technomagic Bioreactor** (`13×9×13`).
- **Décoration (`pack/manifest/modlist.json`)** : ajout de **Rechiseled** (`1.3.0`) + **Fusion (Connected Textures)** (`1.3.20`, client-only) comme équivalent moderne de Chisel sur NeoForge 1.21.1.
- **Quêtes & boucle Productive Bees adaptées au Skyblock** : nouveau chapitre visuel **Arbre des Abeilles (Bee-Tree)** à 92 nœuds sans descriptions (nids → abeilles solitaires → croisements → alliages, gemmes & mods), déblocage de tous les nids (Overworld, Nether et End) dans `#c:is_overworld`, craft direct de la `Honey Bottle` (`1× Glass Bottle + 4× Honeycomb` tamisés de la Terre), remplacement du `Nest Locator` par `Bee Nest` + `Honey Treats` et ajout de l'`Upgrade: Simulator`.

### Corrigé
- **Dépendance Trash Cans / Rechiseled (`supermartijn642configlib 1.1.8`)** : épinglage explicite de `supermartijn642configlib-1.1.8-neoforge-mc1.21.jar` (`LN9BxssP:qKL9jM75` / CF `438332:5546996`) pour éviter la casse liée au renommage amont vers `Papyrus Config Library`.
- **Crash client Productive Bees (`GeneBottle.appendHoverText`)** : ajout du composant `productivebees:bee_name` sur les tâches `gene_bottle` des quêtes FTB Quests, et correction des guides EN/FR (Séquenceur ADN T3, appâts réels des nids Nether/End).

## [0.3.0] - 2026-12-27

### Ajouté
- **Configuration d'Auto-Output par face sur les 9 machines mono-bloc (style Mekanism)** : panneau latéral repliable à gauche du GUI (`SideConfigWidget`) avec mini-aperçu 3×3 en direct, croix 3×3 des 6 faces relatives (`Haut`, `Bas`, `Avant`, `Arrière`, `Gauche`, `Droite`) affichant la direction cardinale et le bloc adjacent, bouton maître `Auto : ON/OFF`, raccourcis `Tout`/`Aucun`, exclusion dynamique EMI, affichage Jade et persistance NBT. Permet le chaînage direct machine → machine sans tuyau sur la Presse mécanique, le Broyeur, l'Assembleur de circuits, le Séquenceur ADN, le Laveur à fluides, le Réacteur chimique (objets & fluide), le Générateur solide, la Chaudière et la Turbine à vapeur.
- **Publication CurseForge 3 projets (Entropic Research + RustOpt + Modpack Beyond Entropy)** : prise en charge dans `pack/scripts/export-pack.py` et `.github/workflows/export-modpack.yml` du mode strict CurseForge (`--cf-strict`, `--er-cf`, `--rustopt-cf` — zéro `.jar` dans `overrides/mods/`, résolution `projectID`/`fileID` dans `manifest.json` & `modlist.html`), métadonnées CurseForge complètes (`neoforge.mods.toml`, icônes 512×512) et kit de publication prêt à l'emploi dans `docs/curseforge/`.
- **Diagnostic de blocage des multiblocs** : quand un multibloc formé ne démarre pas, son interface affiche « Grade ? », « Catalyseur ? » ou « Fluide ? » à la place de « En attente » (détail au survol), et Jade liste la cause complète. Le haut-fourneau signale le grade. La Chambre de fusion et l'Assembleur transfini ne sont pas concernés.
- **Port de contrôle Redstone universel (`redstone_port`) & pause Redstone** : posable à la place de n'importe quel revêtement de mur sur les **15 multiblocks** (sans abaisser le grade structurel), avec clic droit pour basculer *Pause sur signal Haut* ↔ *Actif sur signal Haut*, sortie comparateur proportionnelle à la progression (`0–15`) et affichage Jade. Les machines mono-blocs se mettent également en pause propre (`MachineState.PAUSED`) sous signal Redstone.
- **Port de chauffage électrique (`electric_heater_port`)** : remplace n'importe quel revêtement de mur d'un multibloc thermique (ex. Haut-Fourneau, sans abaisser le grade structurel), chauffe électriquement à la demande jusqu'à la température exacte de la recette active (sans combustible solide) et s'éteint automatiquement (`0 FE/t`) dès qu'il n'y a plus de recette. Affichage Jade et état lumineux `LIT` inclus.
- **Bouton `Purge` fluide dans les 16 GUI à fluides** : vide instantanément les réservoirs internes (et ports fluides liés sur les multiblocks) via `clickMenuButton` pour débloquer un circuit rempli du mauvais fluide.
- **Constructeur de multiblocks enrichi (`MultiblockBuilderItem`)** :
  - `Maj + Clic droit en l'air` bascule entre les modes **Construction** et **Démontage sûr** (récupère toute la structure dans l'inventaire en vidant proprement les ports, puis le contrôleur au 2ᵉ clic).
  - Clic droit sur une **machine mono-bloc** pivote son orientation de 90° sans la casser.
- **Spawn Skyblock personnalisable (`/be_island setspawn` & `/be_island setspawn reset`)** : déplace le point de retour de `/be_island home`, de la 1ʳᵉ connexion et du filet anti-chute dans le vide.
- **Cartographie & QoL inventaire (`pack/manifest/modlist.json`)** : ajout de **Xaero's Minimap**, **Xaero's World Map** et **Inventory Tweaks - ReFoxed** (tri d'inventaire & auto-refill, Modrinth/CurseForge).
- **Agriculture & sylviculture QoL (`pack/manifest/modlist.json`)** : ajout de **Botany Pots** et **Botany Trees** (Modrinth + dépendances *Bookshelf* et *Prickle*) pour automatiser proprement le bois et les cultures en Skyblock dès le début de partie.
- **Terres fertiles améliorables pour Botany Pots (5 paliers T1 → T9)** : ajout de `enriched_farmland` (**×2** vitesse), `catalytic_farmland` (**×3** vitesse, **×1,5** récolte, + Sable/Nether/Soul Sand), `arcane_farmland` (**×5** vitesse, **×2** récolte, sol universel), `bioquantum_farmland` (**×8** vitesse, **×3** récolte, sol universel) et `entropic_farmland` (**×16** vitesse, **×4** récolte, sol universel), avec chaîne de craft évolutive, textures 16×16 dédiées et tooltips bilingues EN/FR.
- **Règles de confort Skyblock par défaut (`SkyblockEvents`)** : désactivation automatique de l'apparition des Phantoms (`doInsomnia = false`) et de la propagation du feu (`doFireTick = false`) à l'initialisation du monde (appliqué une seule fois par sauvegarde, nouveaux mondes et mondes existants).
- **Export universel du modpack (`pack/scripts/export-pack.py` + `.github/workflows/export-modpack.yml`)** : génère un package client ouvert **`.mrpack`** (Modrinth App, PrismLauncher, ATLauncher, MultiMC), un **package client CurseForge `.zip`** (`manifest.json` + `modlist.html` + `overrides/` verrouillant 100 % des 84 mods en 1 clic — y compris tous les mods CurseForge-only — via API CurseForge officielle, CFWidget sans clé ou import PrismLauncher `.pw.toml`), un **Pack Serveur Dédié multi-OS** (`.zip` avec `server.properties` Skyblock, `user_jvm_args.txt`, `start.sh`, `start.bat` et installateur SHA-512 filtrant les mods client-only), les lockfiles reproductibles `pack/manifest/modlock.json` et `pack/manifest/cflock.json`, et une pipeline CI assemblant automatiquement les 6 binaires natifs de *RustOpt* (Windows/Linux/macOS × `x86_64` & `ARM64`).
- **Optimisations `RustOpt` & sommeil adaptatif *Entropic Research*** :
  - **Découplage complet des verrous Rust (`lib.rs`)** : `ThreadPool` Rayon partagé en `RwLock<Arc<ThreadPool>>` + scratchs indépendants par sous-système (`PHYSICS_GRID`, `RENDER_SCRATCH`, `AE2_SCRATCH`, `CHUNK_SCRATCH`, `MERGE_GRID`, `RAD_SCRATCH`), éliminant toute contention Client ↔ Serveur en solo.
  - **Parcours unique serveur & client** : `ServerEntityTickCoordinator` unifie les 3 parcours `EntityTickList` (physique, throttling IA, merge items/XP) en 1 seule passe par tick ; `ClientRenderOffloader` passe en 1 seule passe ; `SpatialGrid` borne le `fill(0)` + prefix-sum à la taille active requise.
  - **Gouverneur adaptatif MSPT / FPS (`AdaptiveGovernor`, section `[adaptive]` dans `rustopt-common.toml`)** : ajuste automatiquement et de façon réversible la cadence AE2, le throttling IA distant, les particules et la densité de foule uniquement sous charge soutenue (affiché dans le HUD `[AUTO]`).
  - **Commande `/rustopt breakdown`** : affiche le profilage en `µs` par accélérateur en jeu.
  - **Sommeil adaptatif (backoff) sur les machines et ports inactifs d'*Entropic Research*** : backoff jusqu'à 10–32 ticks en état `IDLE` / `BLOCKED_OUTPUT` / `NO_ENERGY`, avec réveil instantané dès qu'un item, fluide, upgrade ou énergie arrive.
- **Configuration client du rendu 3D & particules (`ERConfig.CLIENT`)** : nouvelles options `enableMultiblockAnimations`, `enableAmbientParticles`, `lightweightRenderMode` (réduction des subdivisions 3D, suppression des items en orbite et division par 3 des particules ambiantes) et `multiblockRenderDistance` (`16`–`256` blocs), appliquées aux 15 renderers multiblocks (`MultiblockVisualRenderer`, `EntropyReverserRenderer`) et aux particules ambiantes.
- **Validation complète d'accessibilité des recettes dans `pack/scripts/validate-pack.py`** : calcul de point fixe combinant les recettes DataGen, les 13 scripts KubeJS, les tags, les seaux (`ERFluids`), les grades réels (`StructuralTier`) et les prérequis de machines/multiblocks, vérifiant que toutes les recettes actives (hors 4 minerais overworld Skyblock) et tous les items `entropic_research:*` des quêtes FTB Quests sont atteignables.
- **Suite GameTests élargie (23 tests, exécutés en CI)** : couverture du diagnostic (`DiagnosisGameTests`), de l'auto-output par face des machines mono-bloc (`SingleBlockAutoOutputGameTests`) + cycle de vie des 15 multiblocks depuis leurs blueprints (y compris l'Inverseur d'Entropie 13×13×13, l'Accélérateur 13×5×13, le Stabilisateur quantique 11×9×11 et la Chambre de fusion 9×9×9), 4 orientations, évolution des grades du Haut-Fourneau, Port Redstone, purge fluide, mode démontage, round-trip NBT et idempotence de `dropContents`, branchée sur `.github/workflows/ci.yml` (`./gradlew runGameTestServer`).

### Corrigé
- **Compatibilité Powah × Pipez (`PowahPipezCompatMixin`)** : autorise désormais la pose directe des **Energizing Rods** Powah sur les **Energy Pipes** et **Universal Pipes** de Pipez (qui n'exposaient pas de capability FE avant connexion).
- **Quêtes AE2 Skyblock (`t2_digital_dawn.snbt`, `ae2_networks.snbt`)** : remplacement de la `Meteorite Compass` par `8× Sky Stone` et mise à jour des descriptions EN/FR pour indiquer le parcours Skyblock (Tamis sur Sable + Presses craftables).
- **Formatage FTB Quests (`en_us.snbt` / `fr_fr.snbt`)** : échappement des `76` esperluettes littérales (`& ` → `\\& `) pour corriger l'erreur *« Invalid formatting! You must escape whitespace after & with \&! »*, avec vérification automatique ajoutée dans `pack/scripts/validate-pack.py`.
- **Création de monde restreinte au Skyblock (+ Superflat)** : les tags `minecraft:worldgen/world_preset/normal` et `extended` (mod + KubeJS) ainsi que `WorldCreationUiStateMixin` sélectionnent désormais `entropic_research:skyblock` par défaut et limitent les types de monde disponibles à **Beyond Entropy Skyblock** et **Superflat**.
- **Idempotence anti-duplication de `dropContents`** (`AbstractMultiblockControllerBlockEntity`, `AbstractMachineBlockEntity`) : copie des piles et vidage explicite des slots avant `Containers.dropContents` afin d'éviter tout double drop en cas d'appels concurrents ou d'explosions.
- **Fermeture de deux raccourcis de progression** :
  - **T3 (Séquenceur ADN)** : suppression de `entropic_research:chemical_reaction/dna_sequencing` afin que l'échantillon séquencé passe bien par le Séquenceur ADN (`dna_sequencing/sequenced_dna_from_honeycomb`).
  - **T5 (`powah:crystal_nitro`)** : suppression de la voie alternative `beyond_entropy:t5/convergence_powah_nitro` dans `06_t5_arcana_convergence.js` pour conserver uniquement la recette experte Energizing Orb (`10_expert_t1_t5_crossmod.js`).

## [0.2.0] - 2026-12-24

### Ajouté — Extension industrielle, technomagique & endgame (Phases A → D)
- **Architecture multiblock unifiée & Grades structurels évolutifs (`StructuralTier`)** :
  - 6 grades structurels industriels calculés sur le grade minimal des revêtements critiques : **T1 Réfractaire** (`firebrick_casing`), **T3 Acier industriel / Alliage renforcé** (`industrial_steel_casing`, `reinforced_alloy_casing`), **T5 Composite céramique** (`ceramic_composite_casing`), **T7 Supraconducteur** (`superconducting_casing`), **T9 Matière draconique** (`draconic_casing`) et **T11 Entropique transfini** (`entropic_casing`).
  - **Amélioration sur place** : tenir un revêtement de grade supérieur en main secondaire + clic droit sur un contrôleur complet avec le *Constructeur de multiblocks* remplace la structure sans démontage.
  - Bonus passifs cumulables lorsque la structure dépasse le grade requis d'une recette (`-15 %` durée / palier, cap `-50 %` ; `-10 %` FE/t / palier, cap `-40 %`) sans jamais contourner les seuils techniques, avec affichage natif **Jade** et **EMI**.
  - Support natif multi-fluides (jusqu'à 2 entrées + 2 sorties) et **slot Catalyseur / Photomasque dédié non consommé** (`CatalystRequirement`), entièrement compatible AE2 et Parallèle ×16.
- **7 nouveaux multiblocks industriels & endgame** (portant le total à **15 multiblocks orientables** avec previews 3D EMI, auto-build et **AE2 Pattern Provider collé directement sur le Contrôleur**) :
  - **Complexe pétrochimique 5×5×5 (T3–T5)** (`petrochemical_controller` + 3× `petrochemical_core`) : craquage catalytique multi-fluides, polymère technique, acide de gravure, caloporteur purifié, lixiviation Skyblock du Titane et recyclage de solvant.
  - **Unité de photolithographie 5×4×5 (T4–T10)** (`photolithography_controller` + `photolithography_core`) : gravure optique dédiée avec famille de photomasques réutilisables (T4, Arcanique T5, Photonique T7, Neutronium T10) et coque évolutive T5 → T7 → T9 → T11.
  - **Centrale cryogénique 5×5×5 (T5–T8)** (`cryogenic_controller` + 3× `cryogenic_core`) : boucle fermée `liquid_nitrogen ↔ nitrogen_gas` (recondensation à `-50 %` durée/FE), distillation d'`liquid_helium`, trempe d'`superconductor_alloy` et puces quantiques cryogéniques.
  - **Bioréacteur technomagique 5×5×5 (T6–T7)** (`bioreactor_controller` + 3× `bioreactor_core`) : fermentation `arcane_biomass`, enzymes stabilisées, composites bioactifs, amplification génomique draconique sans Dragon et treillis nanocarbone T7 (synergies Botania × Ars Nouveau × Productive Bees).
  - **Accélérateur de particules Synchrotron 13×5×13 (T7–T8)** (`accelerator_controller` + 4× `accelerator_core`) : mégastructure anneau supraconducteur creux avec cour centrale 5×5 libre, tunnel vitré panoramique, refroidissement double Hélium/Azote + recyclage gaz, isotopes exotiques, faisceau d'antimatière et alliages orbitaux.
  - **Forge de matière exotique 5×5×5 (T8–T9)** (`exotic_forge_controller` + 3× `exotic_forge_core`) : allumage du `quark_plasma`, forge d'`exotic_alloy_ingot`, matrices chaotiques et bobines/stabilisateurs draconiques (évolutive T7 → T9 → T11).
  - **Observatoire / Stabilisateur quantique 11×9×11 (T10–T11)** (`quantum_stabilizer_controller` + 3× `quantum_stabilizer_core`) : mégastructure octogonale à 3 noyaux suspendus et slot `spacetime_anchor` réutilisable, condensation du `temporal_fluid`, `degenerate_matter`, `stabilized_spacetime_defect` et accélération Chronos / Entropie Zéro (séparé des Singularités, zéro cycle).
- **2 nouveaux matériaux complets, 9 fluides & 29 composants multi-usages** :
  - Matériaux : **Titane** (`titanium`) et **Alliage supraconducteur** (`superconductor_alloy`) avec formes lingot, pépite, poussière, plaque, tige, engrenage et bloc de stockage.
  - Fluides : `cracked_hydrocarbon`, `etching_acid`, `purified_coolant`, `liquid_nitrogen`, `nitrogen_gas`, `liquid_helium`, `arcane_biomass`, `quark_plasma`, `temporal_fluid` + tags `#c:` associés.
  - 91 nouvelles textures pixel-art 16×16, 7 nouveaux advancements de formation multiblock et `1 077` ressources DataGen générées.
- **Synergies KubeJS inter-mods & 20 nouvelles quêtes guidées EN/FR** :
  - **598 quêtes** FTB Quests bilingues EN/FR (22 chapitres, +20 quêtes réparties de T3 à T11).
  - **200 recettes KubeJS** vérifiées reliant les nouveaux multiblocks à AE2, AdvancedAE, Mekanism (HDPE, Polonium → Antimatière), Ad Astra (carburant, Ice Shards, Calorite), Botania, Ars Nouveau, Productive Bees, Draconic Evolution, Re:Avaritia et OmniSequence.
  - **Blacklist OmniSequence** portée à **61 items protégés** (ajout de `degenerate_matter`, `stabilized_spacetime_defect`, `quantum_stabilizer_controller`, `quantum_stabilizer_core`, synchronisés entre `config/` et `defaultconfigs/`).

### Modifié
- **Mégastructures End-Game (T7 → T12) & Refonte monumentale de l'Inverseur d'Entropie** :
  - **4 mégastructures architecturales ajourées** (posables en 1 clic au Constructeur de multiblocks, previews 3D EMI auto-scalées et animations 3D redimensionnées) :
    - **Accélérateur Synchrotron `13×5×13` (T7–T8)** (`366` blocs, cour 5×5 libre, tunnel vitré et 6 paquets relativistes dans l'anneau).
    - **Cathédrale de Fusion Draconique `9×9×9` (T9)** (`323` blocs, 4 arches d'injection convergeant sur le cœur central + 8 faisceaux).
    - **Observatoire / Stabilisateur Quantique `11×9×11` (T10–T11)** (`461` blocs, 3 noyaux suspendus, double couronne vitrée et orrery monumental à 4 anneaux).
    - **Monolithe Inverseur d'Entropie `13×13×13` (T12)** (`711` blocs, cathédrale octogonale à 4 pylônes internes, trou noir sphérique `endPortal()` colossal, disque d'accrétion à 3 bandes, 3 anneaux gyroscopiques géants, 8 faisceaux + rayon piédestal + jet polaire céleste, 4 items en orbite et GUI cosmique animé `EntropyReverserScreen`).
- **Séquence de démarrage (Boot Sequence) sur les 15 multiblocks + Verrouillage CTM au clac final** :
  - Nouvel état `MachineState.BOOTING` (affiché dans Jade `Initialisation : XX %`, persistant en NBT `BootComplete` pour ne jamais rejouer au relog).
  - À chaque nouvelle formation : 3 à 5 secondes d'allumage progressif avec onde holographique montante, impulsions sonores ascendantes et déploiement fluide des cœurs/anneaux/faisceaux 3D — puis **clac mécanique + onde de choc lumineuse synchronisée à la frame près avec la fusion CTM des casings**.
- **Verres & Revêtements (Casings) connectés natifs (CTM 47 états sans dépendance externe)** :
  - **Verres** : `cleanroom_glass`, `arcane_glass`, `shielded_glass` et `entropic_glass` fusionnent en continu leurs bordures entre vitres adjacentes (`ConnectedGlassBakedModel` + feuilles `64×32`, zéro overdraw).
  - **Revêtements (Casings)** : les 10 revêtements multiblocks (`firebrick` → `entropic_casing`) fusionnent dynamiquement leurs bordures **au clac final de démarrage uniquement** (`ConnectedCasingBakedModel` + `FormedStructureClientCache` + 10 feuilles `64×32` à raccords diagonaux sans couture, isolation par contrôleur et arêtes concaves à 90°), et retrouvent instantanément leur aspect individuel dès que la structure est démontée.
- **Animations 3D temps réel sur l'ensemble des 15 multiblocks (`MultiblockVisualRenderer` + `MultiblockRenderHelper`)** : synchronisation client fluide à 60 FPS, particules ambiantes dédiées et rendu 3D signature pour chaque machine (cœur thermique évolutif T1→T5 & cheminée du Haut-Fourneau, vapeur ascendante de la Tour de distillation, scanner laser de la Salle blanche, anneaux catalytiques pétrochimiques, gravure laser Lissajous évolutive de la Photolithographie, anneaux runiques Mana/Source de la Convergence, givre descendant de la Cryogénie, sphère Cherenkov du Plasma, double hélice ADN du Bioréacteur, faisceau relativiste toroïdal de l'Accélérateur, vortex solaire de la Forge exotique, rituel de fusion à 6 items en orbite, hypercube/tesseract 3D de l'Assembleur transfini et orrery quantique du Stabilisateur).
- **Haut-Fourneau 3×3×3** : désormais évolutif sur place en **T3 Alliage renforcé (`2200 °C`)** et **T5 Composite céramique (`2800 °C`)** pour la métallurgie du Titane, du Silicium haute pureté et de l'acier direct.
- **Automatisation & Ports multiblocks** :
  - `MultiblockPortBlockEntity` (`ITEM_OUTPUT_PORT`) pousse désormais automatiquement vers les inventaires adjacents toutes les 8 ticks ; `FluidPortBlockEntity` passe à `32 000 mB` de capacité et `2 000 mB / 4 ticks`.
  - Exposition directe de la capability `ItemHandler` AE2 sur tous les contrôleurs multiblocks électriques (`cleanroom`, `petrochemical_complex`, `photolithography_unit`, `convergence_chamber`, `cryogenic_plant`, `plasma_synthesizer`, `technomagic_bioreactor`, `particle_accelerator`, `exotic_matter_forge`, `quantum_stabilizer`, `entropy_reverser`, en plus de `fusion_chamber` et `extreme_assembler`).
- **Validation du pack (`pack/scripts/validate-pack.py`)** : enrichie avec vérification des références `entropic_research:*` dans KubeJS, synchronisation stricte de la blacklist OmniSequence (`config/` == `defaultconfigs/`) et détection des cycles de recettes non amorcés.
- **Intégration monorepo de `RustOpt (Beyond Entropy Edition)` (`rustopt/`)** : accélérateur natif Rust SIMD + Rayon (collisions, culling client respectant `getRenderBoundingBox()`/`getViewDistance()`, chargement directionnel de chunks, throttling IA aligné sur la parité `goalSelector.tick()` avec protection `ars_nouveau`/`productivebees`, fusion spatiale items/XP sécurisée préservant `XpOrbTargetingEvent`, et diff AE2 `StorageService` avec compaction des clés mortes), configuré dans `pack/config/rustopt-common.toml`, synchronisé par `pack/scripts/sync-mod.sh` et compilé en CI multi-OS.

### Corrigé
- **Constructeur de multiblocks (`MultiblockBuilderItem`)** : validation de formation désormais unifiée via `IMultiblockController`, corrigeant l'omission de la Chambre de fusion draconique et de l'Assembleur transfini après auto-construction.

## [0.1.2] - 2026-12-23

### Ajouté
- **2 nouveaux multiblocks 5×5×5 d'automatisation AE2** dans *Entropic Research* (compatibles Upgrades universels, Constructeur de multiblocks, previews 3D EMI, Jade, filtre de sortie optionnel et **Pattern Provider AE2 collé directement sur le Contrôleur** avec auto-retour des sorties) :
  - **Chambre de Fusion Draconique 5×5×5 (T9)** (`fusion_chamber_controller` + `fusion_matrix_core`) : exécute dynamiquement toutes les recettes `draconicevolution:fusion_crafting` (18 entrées, respect `consume: false` et `totalEnergy` exact). Gatée en T9 par Fusion Crafting (`draconicevolution:crafting_core` + 4× `basic_crafting_injector` + `awakened_core` + `draconic_singularity_core_t9`).
  - **Assembleur Transfini 5×5×5 (T10)** (`extreme_assembler_controller` + `extreme_assembly_core`) : exécute dynamiquement toutes les recettes Re:Avaritia `shaped_table` / `shapeless_table` (Tiers 1 à 4, 3×3 à 9×9, 36 entrées). Gaté en T10 par Extreme Crafting 9×9 (`avaritia:extreme_crafting_table` + `transfinite_logic_cube` + `assembler_matrix_crafter` / `pattern_provider`).
- **26 nouvelles quêtes guidées bilingues EN/FR** (total porté de 552 à **578 quêtes** sur 22 chapitres) : guides d'automatisation AE2 & Upgrades, cascade de broyage T0, boucle Vapeur & Nether T1, synthèse chimique Uranium/Fluorite T3/T6, parcours complet des multiblocks T9 Draconic Fusion (5 quêtes) et T10 Assembleur Transfini (5 quêtes), règles Singularity Hub T11 et alimentation 1–2 MFE/t T12.

### Modifié — Rééquilibrage de la difficulté (T0 → T12)
- **Upgrades universels (`MachineUpgradeContainer`)** :
  - Facturation énergétique proportionnelle au lot parallèle (`activeBatch`) sur l'ensemble des machines mono-blocs, du Tamis entropique et des 5 multiblocks électriques (plus de `×16` gratuit en FE), et surconsommation de combustible proportionnelle sur le Haut-Fourneau. Buffers/débits FE des machines mono-blocs relevés pour supporter le Parallèle Mk.IV.
  - Recalibrage Vitesse (`+75 %` FE/t par module, `4,0×` à 4 modules) et Efficacité (`-12,5 %` FE/t par module, max `-50 %`), et mise à jour des tooltips EN/FR.
- **Échelle énergétique Endgame & Verre entropique** :
  - `EnergyPortBlockEntity` porté à `100 MFE` de capacité et `8 MFE/t` d'entrée max.
  - Recettes T5–T12 rééchelonnées jusqu'à `1–2 MFE/t` sur l'Inverseur d'Entropie 7×7×7 afin de donner un vrai rôle à Mekanism Fusion et au Draconic Reactor.
  - Recette `entropic_glass` corrigée à `1x Event Horizon Shard → 8x Vitres` (au lieu de 4 shards pour 4 vitres).
- **Lissage T0–T1 (Skyblock)** :
  - Rendement du Tamis entropique sur le Gravier recalibré ; `mekanism:raw_uranium` et `mekanism:fluorite_gem` déplacés vers deux synthèses renouvelables au Réacteur chimique T3+ ; `ancient_debris` retiré du tamis Soul Sand.
  - `cobblegengalore:blockgen` restreint à `end_stone` (pour préserver la chaîne Broyeur Cobble → Gravier → Sable → Poussière minérale) et texte de quête `0E0001` mis à jour en EN/FR.
  - Gating des générateurs et fours tiers early (`ad_astra:coal_generator`, `ironfurnaces`, et générateurs Mekanism `heat`/`solar`/`wind`/`gas_burning`).
- **Dégonflage du mur combinatoire T12 & Blacklist OmniSequence** :
  - Recettes 9×9 T11–T12 (`infinity_catalyst`, `infinity_ingot`, `singularity_stabilizer_core`, `entropy_reverser_controller`, `omniversal_archive`, `zero_entropy_crystal`, `heart_of_beyond_entropy` et items créatifs) rééquilibrées : campagne T12 ramenée de `460` à `116` Lingots d'infini (~`52 045` → ~`2 363` Chaotic Cores) et items créatifs ramenés de `1 392` à `152` Lingots d'infini.
  - Blacklist de duplication `omnisequence-transfinite-server.toml` (`config/` & `defaultconfigs/`) complétée avec les composants signatures T9–T11, et `batch_size` de collecte ajusté de `1000` à `256`.

### Corrigé
- **Chaudière à vapeur (`SteamBoilerBlockEntity`)** : refroidissement accéléré (`-4 °C/t`) lors de la vaporisation sans combustible actif pour fermer l'exploit d'énergie gratuite à l'extinction.

## [0.1.1] - 2026-12-21

### Corrigé
- **Broyeur (`entropic_research:crushing/crushed_dust_from_sand`)** : broyer du Sable donne désormais `1x Poussière minérale` (100 %) + `1x Poussière de silicium` (50 % en sortie secondaire), en accord avec la quête T0 `0018` et sans collision de recettes.

## [0.1.0] - 2026-12-21

### Ajouté
- **Mod cœur `Entropic Research` (Minecraft 1.21.1 · NeoForge `21.1.268`)** :
  - Générateur Skyblock vide, île de départ sculptée (`/be_island`) et **Tamis entropique** manuel/automatisé.
  - Registre déclaratif des matériaux (Étain, Bronze, Fonte, Acier, Silicium + formes industrielles Fer/Cuivre/Or) et fluides (Vapeur, Solvant chimique, Résine photopolymère, Huile lubrifiante).
  - Machines mono-blocs : Générateur solide, Broyeur, Presse mécanique, Laveur à fluides, Chaudière & Turbine vapeur, **Pompe à eau autonome T1**, Assembleur de circuits, Réacteur chimique, Séquenceur ADN, Banc de recherche et upgrades universels (Vitesse, Efficacité, Parallèle Mk.I–IV).
  - 6 multiblocks orientables avec Constructeur de multiblocks et previews 3D EMI : Haut-Fourneau 3×3×3, Tour de distillation 3×5×3, Salle blanche 5×4×5, Chambre de convergence 5×5×5, Synthétiseur à plasma 5×5×5 et Inverseur d'Entropie 7×7×7.
  - Intégrations natives **EMI** et **Jade**, et pont Mixin de compatibilité Botania Revived / Productive Bees.
- **Modpack `Beyond Entropy` (T0 → T12)** :
  - **552 quêtes FTB Quests** bilingues EN/FR réparties en 22 chapitres (campagne T0–T12 + 8 branches de mods).
  - **13 scripts KubeJS expert** : unification `#c:`, boucles Skyblock (pétrole Ad Astra, Sculk pré-table, *Sturdy Bee Cage*, Cataclysm Nether/End), refonte technomagique inter-mods et post-game créatif T12.
  - Outillage dépôt : [download-mods.py](pack/scripts/download-mods.py), [sync-mod.sh](pack/scripts/sync-mod.sh), [validate-pack.py](pack/scripts/validate-pack.py), [bump-version.sh](pack/scripts/bump-version.sh) et CI GitHub Actions.

### Corrigé
- Audit de progression T0–T12 intégralement appliqué : zéro `missing_item` FTB Quests, hub survie T12 (`event_horizon_singularity_hub`), dédoublonnage KubeJS (source de vérité unique), fermeture des variantes créatives Botania et anti-duplication `infinity_nugget` dans OmniSequence.
- Consommation FE et tampon anti-perte (`PendingOutputs`) du Tamis entropique, resynchronisation multijoueur des Advancements du Banc de recherche, préchauffage & routage ports du Haut-Fourneau, et fonte complète des poussières de fer/cuivre/or.
