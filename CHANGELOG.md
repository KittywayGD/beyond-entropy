# Changelog — Beyond Entropy

Toutes les évolutions notables du mod **Entropic Research** et du modpack **Beyond Entropy** sont consignées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et [Semantic Versioning](https://semver.org/lang/fr/) (`MAJOR.MINOR.PATCH`).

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
