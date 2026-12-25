# Beyond Entropy · Audit de progression T0–T12

**État du 25 décembre 2026, commit `74f9483` (version 0.2.0).** Le calcul d'accessibilité ne trouve aucune quête bloquée par une recette.

Cet audit est une lecture du code et un calcul d'accessibilité des recettes. **Aucune partie n'a été jouée.** Il remplace celui du 21 décembre (disponible dans l'historique git).

[Inventaire des 598 quêtes](quetes.csv) · [Opérations KubeJS, instantané du 21/12, non régénéré](operations.csv)

## 1. Résultat du calcul

481 recettes sur 485 actives sont accessibles. Les 4 restantes cuisent du minerai d'étain, probablement introuvable en Skyblock, sans impact : l'étain vient du tamis.

### Grades structurels (choix acté)

[`StructuralTier`](../../mod/src/main/java/com/beyondentropy/entropicresearch/multiblock/StructuralTier.java#L115-L117) classe `firebrick_casing` en `T1_STEEL` (grade 1) et `industrial_steel_casing` en `T3_REINFORCED` (grade 2, au même palier que `reinforced_alloy_casing`), permettant au complexe pétrochimique en acier industriel de produire le polymère technique sans cycle. La documentation (`CHANGELOG.md`) est alignée sur ce comportement.

## 2. Suivi de l'audit du 21 décembre

### Corrigé (vérifié dans le code, pas en jeu)

- Objets `missing_item` des quêtes (quartz, guide Productive Bees, etc.) et contrôleur T12 qui demandait un objet créatif.
- Pétrole renouvelable en Skyblock, Sculk Catalyst sans table Avaritia, cage à abeilles renforcée.
- Recherche terminée en l'absence du joueur : resynchronisation à la connexion.
- Anciennes recettes concurrentes : ME Controller, Reaction Chamber, Quantum Core, contrôleur de fusion, Draconium Core.
- Recettes créatives Botania retirées, pépite d'infini ajoutée à la liste noire OmniSequence, `runic_altar_alt` retiré.
- Tamis : énergie réellement consommée, butin en attente sauvegardé.
- Double broyage du sable, grille du nid d'abeilles, double recette d'End Stone.
- Ordre des quêtes : 021F (cellule 4k), 0412 après 0508, 0805 après 080A, 0806 après 0809, 0904 après 0906, 0A03 après 0A07, 0A04 après 0A05, 0C06 après 0C05.
- Court-circuit ADN T3 (`entropic_research:chemical_reaction/dna_sequencing` retiré au profit du Séquenceur ADN) et double voie `powah:crystal_nitro` T5 (`beyond_entropy:t5/convergence_powah_nitro` retiré au profit de la recette experte Energizing Orb).

### Toujours présent (ou vérifié conforme)

| Palier | Constat |
|---|---|
| T5–T6 *(conforme)* | La PRC Mekanism est déjà présentée dès le T3 (quêtes `0323` et `E0301`), donc son usage dans `050E` (Reaction Chamber) est cohérent. |
| T6–T7 *(conforme)* | `mekanism:hdpe_sheet` est déjà exigé dès le début du T6 (quête `061A`, prérequis direct de `0608`), donc le blindage nucléaire est cohérent. |
| T12 *(assumé)* | 0C09 « Campagne terminée » n'exige que 170 des 597 autres quêtes (chemin critique volontaire pour ne pas bloquer sur les quêtes optionnelles). |
| Transversal | Les recherches valident des Advancements/quêtes mais ne verrouillent pas de machines ni de recettes. |

### Non revérifié

Ces points dépendent des JAR des mods tiers, absents de l'instance `1.21.1` inspectée : acier Ad Astra avant le haut-fourneau, collisions de grilles des métaux, substitutions KubeJS visant un ingrédient absent, ordre Ignitium / Wyvern et Crystal Matrix au T9, synergies de coût T5, singularités dynamiques.

## 3. Autres manques

- **Tests automatisés dans `mod/`** : `compileTestJava` et `test` n'ont pas de sources JUnit dédiées ; en revanche, la suite NeoForge GameTests couvre désormais 15 tests (diagnostic des multiblocks + formation/démontage des 15 multiblocks dont l'Inverseur 13×13×13, 4 orientations, grades, NBT et non-duplication) et est exécutée en CI (`.github/workflows/ci.yml`).
- `pack/scripts/validate-pack.py` vérifie désormais aussi le point fixe complet d'accessibilité des recettes DataGen + KubeJS et de tous les items `entropic_research:*` des quêtes (exécuté en CI).

## 4. Méthode et limites

- `./gradlew build` (JDK 21) réussi, à jour par rapport aux sources.
- `pack/scripts/validate-pack.py` réussi : 598 quêtes, 22 chapitres, 0 cycle de quêtes, EN/FR complet.
- 672 liens entre quêtes, 10 racines.
- Accessibilité : les 13 scripts KubeJS exécutés avec un `event` simulé, tous les mods supposés chargés, combinés aux 324 recettes générées. Point fixe sur les objets et fluides `entropic_research`, le contrôleur, les cœurs et au moins un revêtement accepté par la structure et d'un grade suffisant. **Les objets des autres mods sont supposés accessibles.** Les autres blocs de structure, l'énergie, les quantités et les températures ne sont pas modélisés.
- L'instance Prism `1.21.1` de cette machine ne contient qu'EMI et Entropic Research : aucune recette tierce n'a été inspectée.

## 5. Ordre de validation conseillé

1. Ajouter un test d'accessibilité à `validate-pack.py`, qui ne détecte aujourd'hui que les recettes consommant leur propre sortie.
2. Étendre les GameTests (formation des autres multiblocs, contrôleur T12) et les lancer en CI.
3. Jouer T0 → T5 sur une île neuve avec l'instance complète.
