# Changelog — Beyond Entropy

Toutes les évolutions notables du mod **Entropic Research** et du modpack **Beyond Entropy** sont consignées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et [Semantic Versioning](https://semver.org/lang/fr/) (`MAJOR.MINOR.PATCH`).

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
