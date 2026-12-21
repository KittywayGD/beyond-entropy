# Conventions — Beyond Entropy & Entropic Research

> Référence technique pour `DEV-01`, `DEV-03` et `DEV-09`.

## 1. Identifiants du mod maison

- **Nom d'affichage** : `Entropic Research`
- **Mod ID** *(modifiable avant le premier build)* : `entropic_research`
- **Package Java** *(modifiable avant le premier build)* : `com.beyondentropy.entropicresearch`
- **Versionning** : SemVer `MAJOR.MINOR.PATCH` partagé entre le mod et le modpack (référence dans `VERSION`, historique dans `CHANGELOG.md`, incrémenté via `pack/scripts/bump-version.sh`) :
  - `0.1.x` (`PATCH`) : correctifs de bugs, recettes, quêtes, équilibrage.
  - `0.x.0` (`MINOR`) : nouvelles machines, multiblocks, mécaniques ou jalons majeurs.
  - `1.0.0` (`MAJOR`) : sortie stable v1 complète.

## 2. Nomenclature des ressources (`ResourceLocation`)

Tous les identifiants sont en `snake_case` anglais, courts, explicites et regroupés par rôle :

| Type | Convention | Exemples |
|---|---|---|
| Blocs / Machines | `<tier_ou_type>_<nom>` | `entropic_research:steam_press`, `entropic_research:blast_furnace_controller` |
| Casings / Ports | `<famille>_casing`, `<type>_<io>_port` | `entropic_research:firebrick_casing`, `entropic_research:item_input_port` |
| Matériaux | `<forme>_<materiau>` ou `<materiau>_<forme>` (rester cohérent : **matériau d'abord** recommandé, comme Minecraft/Mekanism) | `entropic_research:bronze_ingot`, `entropic_research:silicon_wafer`, `entropic_research:steel_plate` |
| Fluides | `entropic_research:<nom>` | `entropic_research:crude_oil`, `entropic_research:sulfuric_acid` |
| Recettes | `<type_machine>/<sortie>` | `entropic_research:steam_pressing/bronze_plate` |
| Advancements | `<palier>/<etape>` | `entropic_research:t1/blast_furnace_formed` |
| Tags communs | Utiliser les tags `c:` (NeoForge 1.21.1) | `c:ingots/bronze`, `c:plates/steel`, `c:dusts/silicon` |

## 3. Séparation Mod vs Modpack

| Contenu | Emplacement | Raison |
|---|---|---|
| Blocs, machines, multiblocks, GUI, recherche, Advancements, matériaux de base, DataGen | `mod/` | Code Java typé, performant, réutilisable et testable unitairement. |
| Modifications de recettes des mods tiers (AE2, Mekanism, Botania, Ars Nouveau, Bees, HNN, Draconic, Avaritia) | `pack/kubejs/` | Itération rapide d'équilibrage sans recompiler le mod. |
| Quêtes | `pack/config/ftbquests/` | Éditables directement en jeu puis versionnées en SNBT. |
| Configs par défaut du pack | `pack/defaultconfigs/` & `pack/config/` | Séparation propre entre defaults serveur et préférences client. |

## 4. Branches Git & Commits

- `main` : toujours compilable et cohérent.
- Branches de travail : `feat/<sujet>`, `fix/<sujet>`, `bal/<sujet>`, `quest/<sujet>`.
- Préfixes de tickets / commits (alignés sur `DEV-09`) :
  - `CORE` — socle technique, registries, capabilities, DataGen
  - `MACH` — machines, multiblocks, ports, logique métier
  - `ART` — modèles 3D, textures, animations, GUI, sons
  - `RECIPE` — recettes, tags, intégrations KubeJS / mods tiers
  - `QUEST` — FTB Quests, Advancements, documentation joueur
  - `BAL` — équilibrage, coûts, débits, progression
  - `PERF` — profiling, optimisations MSPT/FPS
  - `QA` — tests, validation de graphe, corrections de bugs
