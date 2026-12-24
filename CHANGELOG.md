# Changelog — Beyond Entropy

Toutes les évolutions notables du mod **Entropic Research** et du modpack **Beyond Entropy** sont consignées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et [Semantic Versioning](https://semver.org/lang/fr/) (`MAJOR.MINOR.PATCH`).

## [0.2.0] - 2026-12-24

### Ajouté — Extension industrielle, technomagique & endgame (Phases A → D)
- **Architecture multiblock unifiée & Grades structurels évolutifs (`StructuralTier`)** :
  - 6 grades structurels industriels calculés sur le grade minimal des revêtements critiques : **T1 Acier/Réfractaire**, **T3 Alliage renforcé** (`reinforced_alloy_casing`), **T5 Composite céramique** (`ceramic_composite_casing`), **T7 Supraconducteur** (`superconducting_casing`), **T9 Matière draconique** (`draconic_casing`) et **T11 Entropique transfini** (`entropic_casing`).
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
