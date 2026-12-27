# Beyond Entropy — Master TODO

> Document de conception et backlog de développement — v0.3.1 · 20 décembre 2026  
> Nom du modpack : **Beyond Entropy** (validé).  
> Nom du mod maison : **Entropic Research** (validé).  
> Plateforme : **Minecraft 1.21.1 · NeoForge · Java 21** (validé).  
> Équipe : développement solo (scope taillé pour rester réaliste, extensible après v1).

> [!NOTE]
> **Document de conception du 20/12/2026, conservé comme backlog.** Il décrit 11 paliers (T0–T10). La version 0.2.0 en compte 13 (T0–T12) avec 15 multiblocks et 598 quêtes. Pour l'état réel : [README](README.md), [CHANGELOG](CHANGELOG.md), [audit](docs/audit-progression/README.md). Les cases cochées n'ont pas été remises à jour.

## 0. Vision du projet

Créer un expert pack technomagique à progression longue, dans lequel les mods ne constituent pas des îlots indépendants. Le mod maison **Entropic Research** apporte ses propres machines, multiblocks, animations, modèles 3D, procédés, matériaux, systèmes de recherche (dont analyse ADN et caractérisation) et recettes intégrées.

**Trois axes principaux :** industrie, sciences avancées et magie (**Botania** & **Ars Nouveau**), soutenus par deux axes transversaux : logistique et bio-données (Productive Bees / génétique ADN et Hostile Neural Networks). La progression conduit à Draconic Evolution, puis à Avaritia, et enfin à une mégastructure de maîtrise de la matière et de création d'un univers.

### Règles de conception

- Pas de Create, ni de ses addons, pas d'Immersive Engineering, pas de PneumaticCraft.
- GregTech n'est pas retenu : **Entropic Research** est le cœur de l'industrie.
- AE2 accessible tôt (**T2**) avec **stockage et autocrafting de base** dès l'entrée ; la montée en gamme (fluides/chimie, câbles denses, P2P) suit les tiers de chimie et de microélectronique, et les **addons AE2** (ExtendedAE, AdvancedAE, Applied Flux) arrivent en **T5** pour le passage à l'échelle.
- Une difficulté fondée sur la production, la recherche, la logistique, les choix et la croissance des usines — jamais sur les crafts manuels répétitifs.
- Chaque nouvelle ressource a des applications durables ; éviter les machines et composants qui ne servent qu'une seule fois.
- Les usines anciennes restent utiles à l'endgame ou peuvent être modernisées.
- Chaque industrie a une identité claire et plusieurs modes de production lorsque cela crée un vrai arbitrage.
- La magie (**Botania** et **Ars Nouveau**) est indispensable à l'industrie avancée ; réciproquement, les sciences et l'industrie aident la magie.
- Les boss et dimensions débloquent des échantillons, modèles de données et technologies, mais ne doivent jamais imposer un farm manuel interminable (automatisation via Hostile Neural Networks et procédés durables).
- Le livre de quêtes (**FTB Quests**) est un pilier du gameplay : il guide le joueur du premier craft à la fin, explique les machines d'Entropic Research, les dépendances et les choix possibles.
- Les recettes, quantités et durées chiffrées seront testées avant d'être figées.
- Ambition de conception : progression longue et dense (plusieurs centaines d'heures pour une première partie complète), calibrée au ressenti réel en playtest plutôt que sur un compteur arbitraire.

### Mode d'emploi

- `[ ]` = tâche à réaliser, `[x]` = validée.
- **P0** = indispensable à la première boucle jouable.
- **P1** = nécessaire à la version complète de son chapitre.
- **P2** = enrichissement, amélioration ou option.
- **Gates** = critères de sortie d'un palier, à valider en jeu.
- Les idées écartées du scope v1 sont conservées en [section 13 (Extensions futures)](#13-parking--extensions-futures-post-v1).

---

## 1. Décisions fondatrices et infrastructure

### 1.1 — P0 · Plateforme et audit des mods

- [x] `SET-01` Identifier les versions de Minecraft candidates → **Minecraft 1.21.1 + NeoForge (Java 21)** retenu.
- [x] `SET-02` Vérifier la disponibilité réelle du noyau v1 en 1.21.1 NeoForge : AE2 (+ ExtendedAE, AdvancedAE, Applied Flux), Mekanism (+ Generators), Powah!, Flux Networks, Industrial Foregoing, Pipez, LaserIO, Modular Routers, XNet, Productive Bees, Hostile Neural Networks, Farmer's Delight, **Ars Nouveau**, Ad Astra, L'Ender's Cataclysm, Draconic Evolution, FTB Quests et KubeJS existent tous officiellement.
- [x] `SET-03` Identifier les ports communautaires pour les deux exceptions : **Botania Revived** (VelronDevs, CurseForge, modid `botania`) et **Re:Avaritia** ou **AvaritiaNeo** ; Blood Magic remplacé par **Ars Nouveau** (officiel et stable en 1.21.1 NeoForge).
- [x] `SET-04` Verrouiller **Minecraft 1.21.1 + NeoForge** (Java 21, Data Components, Capabilities modernes).
- [ ] `SET-05` Vérifier les licences, règles de redistribution, dépendances et conditions relatives à la modification des assets ou des mods.
- [ ] `SET-06` Définir les interfaces qu'**Entropic Research** devra utiliser : énergie (FE), items, fluides, gaz/chimiques, recettes, données, réseau.
- [x] `SET-07` Créer l'instance de référence PrismLauncher **Beyond Entropy** (1.21.1 NeoForge 21.1.268, 31 mods + script `pack/scripts/download-mods.py` & `sync-mod.sh`).
- [ ] `SET-08` Vérifier lancement client *(validé avec les 31 mods, EMI, FTB Quests, KubeJS et Entropic Research)*, démarrage serveur dédié et connexion multijoueur.
- [x] `SET-09` Documenter les incompatibilités et correctifs : collision Mixin entre **Botania Revived 3.0.9** (`PollinateGoalMixin`) et **Productive Bees 13.13.0** (`BeePollinateGoalMixin`) sur `Bee$BeePollinateGoal` corrigée nativement dans **Entropic Research** (`mixin/compat/BeePollinateGoal*Mixin.java`).
- [ ] `SET-10` Confirmer l'absence de Create (et addons), Immersive Engineering, PneumaticCraft et de leurs dépendances résiduelles.

### 1.2 — P0 · Dépôts et développement

- [x] `DEV-01a` Valider les noms : modpack **Beyond Entropy**, mod maison **Entropic Research**.
- [x] `DEV-01b` Choisir le `modid` (`entropic_research`) et les conventions d'identifiants (`com.beyondentropy.entropicresearch`, documentés dans `docs/conventions.md`).
- [x] `DEV-02` Créer les dépôts pour **Entropic Research**, les configurations/scripts du pack et la documentation, ou un monorepo clairement séparé → monorepo initialisé (`mod/`, `pack/`, `docs/`).
- [ ] `DEV-03` Mettre en place Git, branches de développement et versions sémantiques *(repo Git initialisé sur `main`, commits gérés par le dev)*.
- [x] `DEV-04` Configurer JDK 21, Gradle (wrapper 8.12.1, ModDevGradle 2.0.151, NeoForge 21.1.268) et run configurations client/serveur/data — `runData` (151 fichiers générés) et `build` validés.
- [x] `DEV-05` Ajouter un pipeline automatisé de compilation et tests (`.github/workflows/ci.yml`).
- [ ] `DEV-06` Rendre la génération du pack reproductible depuis un manifeste verrouillé.
- [ ] `DEV-07` Séparer configuration utilisateur, configuration serveur, équilibrage du pack et données générées.
- [ ] `DEV-08` Prévoir migrations de sauvegarde, sauvegardes de test et versions stables de recette.
- [x] `DEV-09` Créer une nomenclature des tickets : CORE, ART, MACH, RECIPE, QUEST, BAL, PERF, QA *(documentée dans `docs/conventions.md`)*.
- [ ] `DEV-10` Préparer une procédure de publication privée, alpha, beta puis stable.

### 1.3 — P0 · Design avant accumulation de contenu

- [ ] `DES-01` Écrire un court document de vision et une liste de non-objectifs.
- [ ] `DES-02` Dessiner le graphe orienté des dépendances entre industries et paliers (T0–T10).
- [ ] `DES-03` Identifier les boucles de dépendance circulaires et garantir une recette d'amorçage.
- [ ] `DES-04` Définir les familles de matériaux et leurs propriétés utiles (conductivité, résistance, pureté, etc.).
- [ ] `DES-05` Établir la nomenclature des tiers de composants.
- [ ] `DES-06` Définir les unités de débit, capacité, énergie et température utilisées par l'interface.
- [ ] `DES-07` Choisir ce qui appartient à **Entropic Research**, aux intégrations, aux scripts de recettes et aux quêtes.
- [ ] `DES-08` Construire une matrice des recettes qui débloquent chaque palier, de leurs prérequis et de leurs usages ultérieurs.

---

## 2. Catalogue des mods (périmètre v1 resserré)

> Liste épurée pour éviter les doublons et laisser **Entropic Research** porter l'identité industrielle du pack. Disponibilité vérifiée en **1.21.1 NeoForge** (versions exactes à verrouiller dans le manifeste en `SET-07`).

| Domaine | Mods v1 retenus (1.21.1 NeoForge) | Rôle / niche précise |
|---|---|---|
| Industrie | **Entropic Research**, Mekanism, Industrial Foregoing *(option bio/fluides)* | **Entropic Research** est le cœur (métallurgie, vapeur, pétrochimie, microélectronique, recherche, technomagie). Mekanism couvre le traitement avancé de minerais, les gaz et le nucléaire. |
| Énergie | Powah!, Mekanism Generators, Flux Networks | Powah pour énergie intermédiaire/stockage, Mekanism pour fission/turbines/fusion, Flux Networks en distribution tardive. |
| Stockage | AE2, Functional Storage, Sophisticated Storage/Backpacks | Stockage physique en T0–T1, puis réseau numérique AE2 (stockage + autocrafting de base) dès T2. |
| AE2 avancé (T5–T10) | ExtendedAE, AdvancedAE, Applied Flux, Applied Enhancements, **OmniSequence: Transfinite** *(+ LDLib2)* | T5–T6 : Assembler Matrix, Quantum Computer, FE Cells ; T7–T10 : **OmniSequence: Transfinite** (Sequence Array 10 800 patterns, Virtual Multi-Order CPUs, Nine-Ring Star Orrery, Matter Fabrication Well) pour les milliards de crafts endgame. |
| Logistique | Pipez *(ou Mekanism)*, LaserIO, XNet *(ou Modular Routers)* | Pipez/Mekanism pour les câbles et tuyaux simples dès le début ; LaserIO (+ XNet ou Modular Routers) pour la logistique fine. Pas de convoyeurs 3D maison en v1. |
| Programmation | CC: Tweaked *(option)* | Contrôle d'usines facultatif ; jamais obligatoire pour les recettes de base. |
| Bio-industrie & ADN | **Productive Bees**, **Hostile Neural Networks**, Farmer's Delight, **Botany Pots** (+ **Botany Trees**) | Productive Bees intégré à la recherche ADN/génétique ; Hostile Neural Networks pour la simulation de mobs/boss sans farm manuel ; Farmer's Delight et Botany Pots/Trees pour le confort de culture/bois en Skyblock. |
| Magie | **Botania** *(port Botania Revived)*, **Ars Nouveau** *(officiel)* | Deux piliers très contrastés et complémentaires : mana/automatisation botanique + Source/glyphes/Enchanting Apparatus et automatisation arcanique. |
| Exploration / combat | **L'Ender's Cataclysm** *(+ 1 dimension max en option : Twilight Forest ou Aether)* | Boss et découvertes liés aux échantillons de recherche et modèles HNN, sans multiplier les dimensions. |
| Spatial | Ad Astra | Ressources planétaires, fusées et logistique interplanétaire en T8. |
| Endgame | Draconic Evolution, **Avaritia** *(Re:Avaritia ou AvaritiaNeo)*, Extended Crafting *(option)* | Convergence des industries, fusion crafting, singularités et mégastructure finale. |
| Confort | **FTB Quests**, FTB Ultimine, **EMI** *(retenu)*, Jade, JourneyMap *(ou Xaero's)*, Building Gadgets, Chipped, FramedBlocks | **EMI** intégré nativement dans `entropic_research` (4 catégories + arbre de craft) ; FTB Quests sert de colonne vertébrale pédagogique. |
| Performances | Spark, ModernFix, FerriteCore | Profilage d'abord, ajout conditionnel. |
| **Exclus définitivement** | Create (+ tous addons), Immersive Engineering, PneumaticCraft | Retrait acté par design. |
| **Écartés de la v1** | GregTech, Thermal Series, Tinkers' Construct, Extreme Reactors, Mystical Agriculture, Blood Magic *(pas de port officiel 1.21.1)*, Occultism, Nature's Aura, Forbidden & Arcanus, Astral Sorcery, Thaumcraft, Apotheosis, RFTools Dimensions | Redondants, sans port officiel 1.21.1, trop coûteux à équilibrer en solo ou risqués pour les gates (voir [section 13](#13-parking--extensions-futures-post-v1)). |

### P1 · Traitement de la modlist

- [x] `MOD-01` Marquer chaque mod v1 : essentiel, secondaire, port communautaire ou local (`pack/manifest/modlist.json`, 31 mods structurés).
- [ ] `MOD-02` Trancher les derniers choix mineurs (XNet vs Modular Routers, JourneyMap vs Xaero's, Re:Avaritia vs AvaritiaNeo, dimension optionnelle) *(EMI, Pipez + LaserIO et Jade retenus)*.
- [ ] `MOD-03` Définir la liste des fonctions de confort disponibles dès T0.
- [ ] `MOD-04` Cartographier toutes les recettes vanilla et modded permettant de contourner un gate.
- [x] `MOD-05` Unifier les tags de minerais, lingots, poussières, plaques, engrenages et fluides compatibles (`ERItemTagsProvider` + `pack/kubejs/server_scripts/00_unification.js`).
- [ ] `MOD-06` Auditer loot, trades, drops, structures, récompenses de quêtes, recyclage et worldgen.
- [ ] `MOD-07` Tester les changements de recette via des outils adaptés à la plateforme retenue (KubeJS/datapacks ou API).
- [ ] `MOD-08` Créer une fiche d'intégration et une suite de tests pour chaque mod essentiel.

---

## 3. Entropic Research — architecture technique

### 3.1 — P0 · Socle de données et de simulation

- [x] `CORE-01` Implémenter l'enregistrement des blocs, items, entités de blocs, menus, types de recettes, Data Components et onglet créatif (`registry/ER*.java`).
- [x] `CORE-02` Établir le registre déclaratif des matériaux (`material/ERMaterials.java`, `MaterialEntry`, `MaterialForm`) sans classes par variante ni doublon vanilla.
- [x] `CORE-03` Concevoir un format de recettes versionné/générique (`recipe/AbstractProcessingRecipe`, `ProcessingRecipeSerializer`, `IngredientWithCount`, `ChanceOutput`, `MechanicalPressRecipe`).
- [x] `CORE-04` Implémenter inventaires, réservoirs fluides (`FluidTank` + `Capabilities.FluidHandler.BLOCK`) et buffer énergétique FE (`MachineEnergyStorage`) avec limites et transferts atomiques.
- [x] `CORE-05` Supporter entrées/sorties multiples et séparation entrée/sortie pour l'automatisation (`SidedItemHandler`, `ERCapabilities`) *(configuration par face à affiner si besoin)*.
- [x] `CORE-06` Gérer blocage de sortie (`BLOCKED_OUTPUT`), manque d'énergie (`NO_ENERGY`), interruption et reprise sans duplication (`AbstractMachineBlockEntity`).
- [ ] `CORE-07` Prendre en charge sauvegarde/rechargement, changement de dimension et déchargement des chunks *(sérialisation NBT 1.21.1 en place, à valider en test in-game)*.
- [x] `CORE-08` Maintenir la simulation strictement côté serveur (`AbstractMachineBlockEntity#serverTick`) ; le client reçoit uniquement les états de `ContainerData`.
- [x] `CORE-09` Créer synchronisation compacte 32-bit de l'énergie, de la progression et de l'état diagnostique dans les menus (`ContainerData` + `MechanicalPressMenu`).
- [x] `CORE-10` Mettre en place un cache des recettes invalidé lors des rechargements de données (`RecipeCacheInvalidator`).
- [x] `CORE-11` Concevoir une couche d'intégration item/énergie NeoForge 1.21.1 (`ERCapabilities` via `Capabilities.ItemHandler` / `EnergyStorage`).
- [x] `CORE-12` Générer automatiquement tags `c:`, loot tables, recettes, advancements, blockstates, modèles et traductions EN/FR via DataGen (`datagen/ER*.java`, 248 fichiers générés).
- [ ] `CORE-13` Prévoir logs de diagnostic activables, commandes de debug et outils d'administration.
- [x] `CORE-14` Ajouter des déclencheurs d'Advancements vanilla propres au mod (`MultiblockFormedTrigger`, `ResearchCompletedTrigger`, `ERAdvancementProvider`) pour s'interfacer simplement avec FTB Quests.

### 3.2 — P0/P1 · Framework de machines et multiblocks

- [x] `MACH-01` Créer la machine mono-bloc de référence (**Presse mécanique** `entropic_research:mechanical_press`) avec recette data-driven, progression, GUI diagnostique et capabilities.
- [x] `MACH-02` Créer la machine multientrées/multisorties avec fluides (**Laveur à fluides** `entropic_research:fluid_washer` + `FluidWashingRecipe` + catégorie EMI).
- [x] `MACH-03` Créer des modules facultatifs de capacité, puissance et débit (`speed_upgrade`, `efficiency_upgrade`, `parallel_upgrade_t1..t4`, clic droit sur toute machine/multiblock + Jade).
- [x] `MACH-04` Définir les upgrades sans multiplicateurs illimités ni contournement des paliers (cap 4× Vitesse = 4.0×, 4× Efficacité = -75% FE, 1× Parallèle Mk.I–IV = ×2/×4/×8/×16).
- [x] `MACH-05` Créer la structure multiblock de référence (**Haut-Fourneau 3×3×3** : `blast_furnace_controller`, `firebrick_casing`, `item_input_port`, `item_output_port`).
- [x] `MACH-06` Définir les structures par motif orientable en 4 directions (`multiblock/MultiblockPattern.java`).
- [x] `MACH-07` Implémenter validation à la formation et périodiquement (toutes les 40 ticks), sans rescanner chaque tick.
- [x] `MACH-08` Gérer désassemblage sûr, inventaires conservés et absence de duplication (`dropContents` sur contrôleur et ports).
- [x] `MACH-09` Concevoir la visualisation des blocs manquants (particules de guidage + message coordonnées/bloc attendu dans `MultiblockPattern` / `BlastFurnaceControllerBlock`).
- [x] `MACH-10` Mettre en place les premiers ports spécialisés (`item_input_port`, `item_output_port` avec `Capabilities.ItemHandler.BLOCK`).
- [x] `MACH-11` Implémenter plusieurs opérations parallèles avec allocation et débit plafonnés (`MachineUpgradeContainer` ×2/×4/×8/×16 sur toutes les machines et les 6 multiblocks + Port d'énergie 131 072 FE/t).
- [ ] `MACH-12` Ajouter modes de production par lots et continu lorsque le gameplay le justifie.
- [x] `MACH-13` Réserver température et pression aux quelques multiblocks où elles créent de vraies décisions (température 20–1600 °C implémentée sur le Haut-Fourneau + `BlastFurnaceRecipe#minTemperature`).
- [ ] `MACH-14` Prévoir états stable, chauffe, actif, à l'arrêt, bloqué et en défaut ; éviter les pannes aléatoires punitives.
- [ ] `MACH-15` Tester les performances de structures complexes en rotation, en frontière de chunk et en multijoueur.

### 3.3 — P0/P1 · Assets, rendu, interface et immersion

- [ ] `ART-01` Définir une identité visuelle par génération : brique, fonte, acier, céramique, salle blanche, nucléaire, quantique, arcanique.
- [ ] `ART-02` Concevoir un kit de pièces modulaires originales : moteurs, vannes, cuves, panneaux, ports.
- [ ] `ART-03` Choisir le pipeline de modèles 3D, textures, animations et export compatibles (ex. Blockbench + GeckoLib/natif selon loader).
- [ ] `ART-04` Produire une machine complète de référence (modèle, texture, GUI, sons, animation).
- [ ] `ART-05` Créer animations d'état : rotation, piston, chauffe, remplissage, manipulation de wafer, arrêt.
- [ ] `ART-06` Créer feedback lumineux et sonore lié au fonctionnement réel, pas une animation décorative permanente.
- [ ] `ART-07` Concevoir icônes de minerais, poussières, wafers, échantillons ADN, composants, catalyseurs et fluides.
- [ ] `ART-08` Décliner les modèles des casings et contrôleurs de multiblocks.
- [ ] `ART-09` Créer un guide visuel : palette, proportions, lisibilité, état des machines, nomenclature.
- [ ] `ART-10` Afficher progression, énergie, débit, capacité, température (si applicable) et cause exacte des blocages dans les GUI.
- [x] `ART-11` Ajouter intégration complète à **EMI** (`compat/emi/EREmiPlugin.java` : 9 catégories dont Tour de distillation et Salle blanche) et au HUD **Jade** (`compat/jade/ERJadePlugin.java` : statut, progression %, FE/t, vapeur mB/t, température °C, formation multiblock sur les 3 multiblocks, recherche active).
- [ ] `ART-12` Prévoir réduction des animations, distance de rendu configurable et mode léger.
- [ ] `ART-13` Tester les textures à la résolution de jeu et les interfaces sur différentes tailles d'écran.

### 3.4 — P1 · Intégration logistique (sans câbles ni convoyeurs maison)

- [ ] `LOG-01` S'appuyer sur l'API FE standard et les câbles/tuyaux existants (Pipez ou Mekanism) dès T1–T2 ; gérer les limites de tier directement sur les ports de machines d'**Entropic Research**.
- [ ] `LOG-02` Définir la progression des upgrades Pipez/Mekanism, puis de LaserIO (+ XNet ou Modular Routers) pour la logistique fine.
- [ ] `LOG-03` Aligner les recettes des tuyaux/câbles sur les matériaux des paliers (cuivre/bronze/acier/polymères/puces).
- [ ] `LOG-04` Éviter la téléportation globale précoce ; réserver Flux Networks et le transport sans fil/interdimensionnel aux paliers appropriés (T5+ / T8).
- [ ] `LOG-05` Assurer la compatibilité propre des machines et multiblocks d'**Entropic Research** avec AE2, Pipez/Mekanism et LaserIO (filtrage, push/pull par face, pattern providers).
- [ ] `LOG-06` Tester une usine saturée avec boucles, buffers et chunks partiellement chargés.

---

## 4. Progression globale (11 paliers : T0 à T10)

La grille est volontairement resserrée en **11 paliers denses (T0–T10)** pour rester maintenable en solo tout en conservant l'intégralité du voyage. Les branches **Magie** (Botania & Ars Nouveau), **Génétique ADN** (Productive Bees) et **Simulation** (Hostile Neural Networks) démarrent en parallèle dès T1–T3 et convergent en force à partir de T5.

| Palier | Axe dominant | Déblocage clé | Progression AE2 & Logistique | Gate de sortie |
|---|---|---|---|---|
| **T0** | Survie & Métallurgie primitive | Outils, four rudimentaire, fonte, moules, alliages | Stockage physique (Functional / Sophisticated) | Production fiable de bronze, fonte et pièces métalliques |
| **T1** | Vapeur & Mécanisation | Chaudière, presse, broyeur, haut-fourneau multiblock | Trémies + premiers tuyaux (Pipez / Mekanism basiques) | Chaîne métallurgique automatique (acier) |
| **T2** | Électrification & AE2 initial | Générateurs, moteurs, machines électriques, circuits simples | **AE2 base : stockage (1k–16k) + autocrafting initial** (Pattern Provider, Molecular Assembler, CPUs 1k–4k) | Base électrifiée avec réseau ME + autocrafting de base |
| **T3** | Pétrochimie, Chimie & Bio-ADN | Distillation, polymères, réacteurs, fermenteurs, début ADN (Bees) & HNN | Cellules fluides/chimiques AE2, upgrades Pipez/LaserIO | Production chimique/polymère stable + premières chaînes bio/ADN |
| **T4** | Électronique & Microélectronique | Silicium pur, wafers, lithographie, dopage, puces, salle blanche | Câbles denses AE2, P2P, cellules 64k, co-processeurs avancés | Chaîne automatisée de microprocesseurs |
| **T5** | Usine Autonome & Magie Industrielle | Passage à l'échelle **Botania** + **Ars Nouveau**, composants technomagiques | **Addons AE2** (ExtendedAE, AdvancedAE, Applied Flux), Assembler Matrix, gros CPUs | Microprocesseur technomagique & usine autonome |
| **T6** | Nucléaire — Fission & Fusion | Combustibles, fission/turbines, isotopes, fusion haute énergie | Réseaux énergétiques haute capacité (Powah / Flux Networks) | Production continue haute énergie & matériaux irradiés/plasma |
| **T7** | Nanotechnologies | Céramiques, substrats imprégnés de mana, litho avancée, nano-puces | Entrée **OmniSequence: Transfinite** (Sequence Array, Virtual Multi-Order CPUs) & optimisation haut débit | Composants nanométriques technomagiques |
| **T8** | Espace & Physique Quantique | Fusées Ad Astra, ressources planétaires, accélérateur, matière exotique | Quantum Bridge interplanétaire + **OmniSequence: Transfinite** (*Omni-Computation / Event Horizon*) | Chaîne extraterrestre et quantique automatisée |
| **T9** | Convergence, Draconique & Chaotique | Draconium purifié, Fusion Crafting, stabilisation chaotique, boss HNN avancés | **Nine-Ring Star Orrery** & logistique multi-usines haute puissance | Industrie draconique & confinement chaotique stables |
| **T10** | Avaritia & *Beyond Entropy* | Singularités multi-industries, Infinity, mégastructure finale | **OmniSequence: Transfinite** (*Transfinite / Matter Fabrication Well*) pour milliards de crafts | Mégastructure activée et stabilisée |

> **Note AE2 :** débloquer l'autocrafting de base dès T2 supprime les crafts manuels répétitifs en T3–T4, tandis que les petits CPUs incitent naturellement à automatiser en continu (*passive automation*) les lignes de chimie et de wafers avant le gros saut d'échelle des addons AE2 en T5.

### Liste de gates techniques (P1)

- [ ] `GATE-01` Prototyper le système de découverte et recherche par étapes persistantes dans **Entropic Research**.
- [ ] `GATE-02` Privilégier des gates par preuves d'industrialisation, recettes et recherches plutôt que des compteurs arbitraires.
- [ ] `GATE-03` Décider des recherches partagées en équipe et du comportement lorsqu'un joueur rejoint un serveur.
- [ ] `GATE-04` Pour chaque palier T0–T10, définir recettes d'amorçage, ressources renouvelables, débouchés et voie de sortie.
- [ ] `GATE-05` Pour chaque transition, lister recettes alternatives, butins, échanges et imports qui pourraient contourner le gate.
- [ ] `GATE-06` Tester la progression en mode survie, sans commandes ni ressources préexistantes.

---

## 5. Chapitres : industrie et science

### T0–T1 · Survie, métallurgie et vapeur — P0

- [x] `EARLY-01` Créer la boucle T0 survie complète (worldgen `tin_ore` / `deepslate_tin_ore`, cuivre, fer, charbon) sans crafts pénibles.
- [x] `EARLY-02` Concevoir l'amorçage T0 (**Marteau de forge** `forge_hammer` réutilisable en craft : poussières 1:1 et plaques 2:1 avant machines).
- [x] `EARLY-03` Introduire cuivre, étain, bronze, fer, fonte et acier avec un ordre de déblocage clair (`ERMaterials` + `ERRecipeProvider`).
- [x] `EARLY-04` Créer plaques, tiges, engrenages et poussières unifiés sous les tags `c:` (`ERMaterials`).
- [x] `EARLY-05` Créer **Broyeur** (`crusher`, 2× poussières + sous-produits probabilistes), **Presse mécanique** (`mechanical_press`, 1:1 plaques) et **Générateur à combustible solide** (`solid_generator`, 40 FE/t) pour une boucle T0–T1 100 % autonome.
- [x] `EARLY-06` Créer la **Chaudière à vapeur** (`steam_boiler` + fluide `entropic_research:steam` / `#c:steam`, chauffe 20–300 °C, eau → vapeur 40 mB/t avec poussée automatique).
- [x] `EARLY-07` Développer la **Turbine à vapeur** (`steam_turbine`, 40 mB/t → 160 FE/t) et le **Laveur à fluides** (`fluid_washer`, 50% sous-produits + 100% Silicium depuis le sable) + recettes Tiges/Engrenages.
- [x] `EARLY-08` Développer le premier haut-fourneau multiblock 3×3×3 (chaleur 20–1600 °C, combustible, ports E/S, recettes bronze/fonte/acier).
- [ ] `EARLY-09` Intégrer stockage physique (Functional/Sophisticated) et premiers tuyaux (Pipez ou Mekanism basiques) pour automatiser cette chaîne.
- [ ] `EARLY-10` Définir une recette automatisable de bronze/acier qui permette de bâtir les premiers équipements électriques.
- [x] `EARLY-11` Réaliser les chapitres **T0 (*From Dust*)** et **T1 (*Under Pressure*)** dans FTB Quests (bilingues EN/FR) *(playtest survie de zéro à valider en jeu)*.
- [ ] `EARLY-12` Mesurer le temps passé en crafts manuels et supprimer les étapes inutilement répétitives.

### T2 · Électrification et AE2 initial (stockage + autocrafting de base) — P0/P1

- [x] `ELEC-01` Créer bobines de cuivre (`copper_coil`), moteurs électriques (`electric_motor`) et l'**Assembleur de circuits** (`circuit_assembler`, rendement ×2 sur moteurs/circuits + EMI/Jade).
- [ ] `ELEC-02` Établir la courbe de puissance initiale et les limites de transfert par tier de port.
- [ ] `ELEC-03` Créer four, broyeur et presse électriques avec gain de coût/débit visible.
- [x] `ELEC-04` Intégrer **Powah!** (Dielectric Casing sur plaques d'acier, Energizing Orb sur circuits T2 + chapitre FTB Quests complet dédié `powah_energy.snbt`).
- [ ] `ELEC-05` Introduire stockage énergétique et diagnostic de surcharge.
- [x] `ELEC-06` Créer circuits logiques de base (`basic_circuit`) et la recherche T2 (`early_electrification` + Advancement).
- [x] `ELEC-07` Remanier les recettes d'amorçage AE2 (Inscriber, Energy Acceptor, ME Drive, ME Controller dans `02_t2_ae2_powah.js`) + pont Silicium T1 (`silicon_ingot` ↔ `ae2:silicon`) sans boucle bloquante.
- [x] `ELEC-08` Donner accès en T2 au noyau AE2 complet de base : ME Controller, stockage 1k–16k, câbles 8 canaux, **Pattern Provider, Molecular Assembler, Crafting Storage 1k–4k et co-processeurs de base** + chapitre FTB Quests complet dédié (`ae2_networks.snbt`).
- [x] `ELEC-09` Verrouiller proprement les Tunnels P2P (Feuilles de polymère T3) et les addons AE2 (**ExtendedAE**, **AdvancedAE**, **Applied Flux**) derrière les Cœurs de données neurales / Réacteur chimique dans `03_t3_chemistry_bio_gates.js` (prêt pour le verrouillage final T5).
- [ ] `ELEC-10` Valider une base électrifiée capable de stocker et d'autocrafter ses composants de base avant d'entrer en chimie.

### T3 · Pétrochimie, chimie et bio-industrie — P1

- [ ] `CHEM-01` Définir la worldgen des ressources pétrolières et leurs alternatives renouvelables tardives.
- [ ] `CHEM-02` Créer pompe d'extraction, cuve de stockage et intégration aux tuyaux de fluides.
- [x] `CHEM-03` Concevoir la **Tour de distillation multiblock 3×5×3** (`distillation_tower_controller`, `industrial_steel_casing`, ports universels `fluid_input_port` / `fluid_output_port` / `energy_input_port`, fractionnant le Solvant en `photoresist_resin` + `lubricant_oil` + polymères).
- [ ] `CHEM-04` Créer craquage, reformage et synthèse de précurseurs (simplifiés pour le gameplay).
- [x] `CHEM-05` Introduire solvant chimique (`chemical_solvent` / `#c:solvents`), catalyseur industriel (`chemical_catalyst`), polymères (`polymer_pellet`, `polymer_sheet`), fioles ADN (`dna_sample_empty`, `dna_sample_sequenced`) et `neural_data_core`.
- [x] `CHEM-06` Concevoir le **Réacteur chimique** (`chemical_reactor` : 2 entrées items + fluide → item + fluide auto-poussé, EMI + Jade) et relier Mekanism (`steel_casing`), LaserIO, Productive Bees et Hostile Neural Networks dans `03_t3_chemistry_bio_gates.js`.
- [ ] `CHEM-07` Créer familles d'acides, bases, gaz et produits de purification à usages multiples.
- [ ] `CHEM-08` Définir catalyseurs consommables/régénérables avec signalement clair de leur usure.
- [ ] `CHEM-09` Mettre en place recyclage et débouchés de sous-produits sans boucles à gain net abusif.
- [ ] `CHEM-10` Créer un traitement de pureté par grades discrets, sans multiplier inutilement les items.
- [ ] `CHEM-11` Relier le traitement des minerais Mekanism à l'industrie chimique ; équilibrer les voies de multiplication.
- [ ] `CHEM-12` Débloquer les cellules fluides/chimiques AE2 et les upgrades logistiques (LaserIO / Pipez avancés) adaptés à la chimie.
- [ ] `CHEM-13` Créer des voies d'obtention pour titane, tungstène et alliages avancés.
- [ ] `CHEM-14` Valider une usine chimique continue fournissant polymères, réactifs et solvants aux branches suivantes.

### T4 · Électronique et microélectronique — P1

- [ ] `MICRO-01` Définir composants passifs, diodes, transistors et premières cartes.
- [ ] `MICRO-02` Introduire les grades de silicium et sa purification industrielle.
- [x] `MICRO-03` Créer la **Salle blanche multiblock 5×4×5** (`cleanroom_controller`, `cleanroom_casing`, `cleanroom_glass`), la croissance monocristalline (`monocrystal_silicon_boule`) et la découpe de wafers (`silicon_wafer`).
- [ ] `MICRO-04` Créer préparation et nettoyage de wafers avec solvants/recyclage.
- [ ] `MICRO-05` Concevoir dépôt de couches et oxydation simplifiés.
- [x] `MICRO-06` Concevoir photolithographie en Salle blanche avec masque réutilisable (`lithography_mask`, recyclé intact) et résine photopolymère (`photoresist_resin` issue de la Tour de distillation) → `etched_wafer`.
- [ ] `MICRO-07` Concevoir gravure et dopage avec réactifs chimiques.
- [ ] `MICRO-08` Concevoir dépôt métallique et interconnexions.
- [x] `MICRO-09` Créer découpe de dies (`logic_die`) et encapsulation en **Microprocesseur industriel T4** (`microprocessor_t4`) + recherche/Advancement `t4/silicon_microelectronics` + synergies AE2/ExtendedAE (`05_t4_microelectronics.js`).
- [ ] `MICRO-10` Définir rendements de wafers et lots sans punition aléatoire : qualité prévisible et améliorable par recherche.
- [ ] `MICRO-11` Concevoir classes de puces : logique, mémoire, puissance, contrôle et calcul.
- [ ] `MICRO-12` Débloquer câbles denses AE2, P2P, cellules 64k et co-processeurs avancés grâce aux puces produites ; unifier les composants de Mekanism, Powah et HNN.
- [ ] `MICRO-13` Ajouter banc de caractérisation et recherches d'amélioration de procédés.
- [ ] `MICRO-14` Réaliser les modèles de salle blanche et animations de manipulation du wafer.
- [ ] `MICRO-15` Valider la fabrication automatisée de puces et leur demande croissante dans les paliers suivants.

### T5 · Usines autonomes (Addons AE2) et magie industrielle — P1

- [x] `AUTO-01` Débloquer les **addons AE2** retenus (ExtendedAE, AdvancedAE, Applied Flux) : Extended Pattern Providers, Assembler Matrix, gros CPUs / Quantum Computer, gestion énergie/fluides à grande échelle (`05_t4_microelectronics.js` + `06_t5_arcana_convergence.js`).
- [x] `AUTO-02` Intégrer les recettes de ces addons autour des microprocesseurs T4 et des premiers composants technomagiques (Botania / Ars Nouveau).
- [x] `AUTO-03` Créer des quêtes expliquant stocks maintenus, buffers, traitement par lots et passage à l'échelle avec les addons AE2 (`t5_arcana.snbt` + `ae2_networks.snbt`).
- [x] `AUTO-04` Développer la **Chambre de convergence arcanique (`5×5×5`)** d'**Entropic Research** (`arcane_casing`, `arcane_glass`, `arcane_focus_core`, `convergence_chamber_controller`, preview 3D EMI + `multiblock_builder`) combinant microélectronique, mana (Botania) et Source (Ars Nouveau).
- [x] `AUTO-05` Introduire le **Processeur arcanique T5** (`arcane_processor_t5`), la **Matrice d'infusion entropique** et le **Cœur de convergence T5** (`convergence_core_t5`) comme pivots vers les paliers T6–T10 (+ recherche/Advancement `t5/arcane_convergence`).
- [ ] `AUTO-06` Valider une usine autonome capable de produire ses propres machines, réactifs et composants technomagiques à grande échelle.

### T6 · Nucléaire — fission et fusion — P1

- [x] `NUC-01` Définir le rôle distinct de Mekanism Generators (fission, turbines, fusion), Powah (réacteurs compacts) et **Entropic Research** (Synthétiseur à plasma haute énergie `5×5×5`).
- [x] `NUC-02` Construire une chaîne de combustible intégrée aux industries chimique, métallurgique et Skyblock/ADN (`07_skyblock_loop.js` + `08_t6_nuclear_criticality.js`).
- [x] `NUC-03` Créer interfaces de refroidissement, conversion et stockage énergétique (Flux Networks + Port d'énergie universel 32 768 FE/t).
- [x] `NUC-04` Gérer retraitement et stockage des déchets nucléaires avec débouchés utiles (Polonium, Plutonium, Antimatière SPS + amplification haute énergie).
- [x] `NUC-05` Introduire enrichissement isotopique et combustibles de fusion (`fusion_reactor_controller` ancré sur `stabilized_plasma_cell` + `convergence_core_t5`).
- [x] `NUC-06` Mettre en place le **Synthétiseur à plasma haute énergie (`5×5×5`)** produisant `enriched_actinide_pellet`, `stabilized_plasma_cell`, `antimatter_catalyst` et `singularity_conduit_t6` (+ recherche `t6/high_energy_physics`, preview 3D EMI & Constructeur).
- [x] `NUC-07` Créer machines et casings blindés haute énergie (`shielded_casing`, `shielded_glass`, `plasma_containment_core`) réutilisant les matériaux des anciens tiers.
- [ ] `NUC-08` Tester stabilité, arrêt d'urgence et reprise sans punition démesurée.
- [ ] `NUC-09` Équilibrer puissance continue, puissance de pointe et destinations réelles de l'énergie produite.
- [ ] `NUC-10` Valider des procédés dont le débit exige réellement une infrastructure nucléaire/fusion.

### T7 · Nanotechnologies — P1

- [ ] `NANO-01` Introduire céramiques, matériaux composites et substrats avancés.
- [ ] `NANO-02` Développer la fabrication de nano-composants nécessitant des grades de pureté supérieurs.
- [ ] `NANO-03` Créer une génération avancée de lithographie (photonique imprégnée de mana), dépôt et test.
- [ ] `NANO-04` Créer composants de calcul, capteurs, mémoires et contrôle pour le spatial et le quantique.
- [ ] `NANO-05` Ajouter procédés plus denses mais exigeants en énergie haute tension, réactifs et stabilité arcanique.
- [ ] `NANO-06` Valider que les usines de microélectronique T4 restent utiles pour les composants standards.

### T8 · Espace, quantique et dimensions — P1

- [ ] `SPACE-01` Définir l'intégration d'Ad Astra et la worldgen des planètes retenues.
- [ ] `SPACE-02` Relier recettes de fusées et équipements à la métallurgie, aux polymères, aux puces et à la nano.
- [ ] `SPACE-03` Attribuer un rôle industriel distinct aux ressources de chaque planète.
- [ ] `SPACE-04` Définir premières contraintes planétaires et moyens d'industrialiser chaque site.
- [ ] `SPACE-05` Débloquer la logistique interplanétaire graduelle puis les liaisons AE2 longue distance (Quantum Bridge / Wireless dimensionnel).
- [ ] `SPACE-06` Prévoir une voie d'automatisation durable de chaque ressource une fois la planète maîtrisée (foreuses, abeilles spatiales/ADN, etc.).
- [ ] `SPACE-07` Définir la recherche en physique avancée orientée gameplay.
- [ ] `SPACE-08` Concevoir accélérateur multiblock, chambre à vide et stabilisateur dimensionnel.
- [ ] `SPACE-09` Créer matières exotiques et composants quantiques en convergence avec nanoélectronique, Botania et Ars Nouveau.
- [ ] `SPACE-10` Valider une chaîne extraterrestre et quantique sans allers-retours manuels permanents.

---

## 6. Branches transversales : magie, ADN et simulation

### 6.1 — P1 · Magie (Botania & Ars Nouveau)

- [ ] `MAG-01` Définir l'accès précoce à la magie dès T1–T3 (découverte, petites quantités, premiers usages utiles) avant sa mise à l'échelle industrielle en T5.
- [ ] `MAG-02` Intégrer **Botania** (*Botania Revived*) : génération automatisée de mana, composants botaniques, alliages/substrats imprégnés de mana (Terrasteel, Elven, etc.) intégrés à l'industrie ; vérifier la stabilité du port dès l'instance de référence.
- [ ] `MAG-03` Intégrer **Ars Nouveau** : génération et transport de Source, Source Gems, Enchanting Apparatus, Imbuement Chamber, glyphes et automatisation arcanique (avec synergies possibles via AE2 / Starbuncles).
- [ ] `MAG-04` Créer recherche arcanique et outils d'analyse dans **Entropic Research** pour relier Mana, Source et science des matériaux.
- [ ] `MAG-05` Concevoir catalyseurs runiques, gemmes dopées et substrats enrichis en Mana/Source utilisés en chimie et microélectronique.
- [ ] `MAG-06` Introduire des usages magiques des pièces industrielles (polymères, alliages, circuits pour automatiser appareils d'enchantement, relais de Source et flux de Mana).
- [ ] `MAG-07` Développer deux machines/multiblocks hybrides phares : **condensateur de Source arcanique** (Ars Nouveau + industrie) et **lithographe photonique / réacteur de transmutation imprégné de mana** (Botania + industrie).
- [ ] `MAG-08` Définir des interfaces explicites entre FE, Mana et Source, sans conversion libre et infinie qui trivialiserait l'une des énergies.
- [ ] `MAG-09` Tester les chaînes Botania et Ars Nouveau à débit industriel (T5–T10) et ajouter les passerelles d'automatisation nécessaires.
- [ ] `MAG-10` Équilibrer sorts, glyphes, équipements, anneaux et téléportations pour respecter les paliers.

### 6.2 — P1 · Bio-industrie, génétique ADN (Productive Bees) et simulation (HNN)

- [ ] `BIO-01` Mettre en place la chaîne agriculture → biomasse → fermentation → enzymes, nutriments et solvants biologiques (avec Farmer's Delight pour le confort alimentaire).
- [ ] `BIO-02` Créer bioréacteur et fermenteur dans **Entropic Research** (ou en synergie avec Industrial Foregoing si retenu).
- [x] `BIO-03` Intégrer **Productive Bees** autour d'une vraie mécanique d'**étude d'ADN et de génétique** dans **Entropic Research** (`dna_sequencer`, `mutagenic_enzyme`, `arcane_mycelium_culture`, `draconic_genome_strand` + config abeilles ×4 plus rapide anti-AFK).
- [ ] `BIO-04` Lier les espèces productrices de ressources (métaux rares, précurseurs chimiques, composants magiques/spatiaux) aux découvertes de recherche et aux gates de paliers, pour ne pas rendre le minage ou la chimie obsolètes trop tôt.
- [ ] `BIO-05` Intégrer **Hostile Neural Networks (HNN)** comme branche « simulation et modèles de données » : recettes des matrices, chambres de simulation et fabricateurs alignées sur les circuits et l'énergie de T3–T5.
- [ ] `BIO-06` Utiliser HNN pour automatiser durablement les drops de mobs et de boss (vanilla, Cataclysm, etc.) une fois le premier spécimen étudié/vaincu.
- [ ] `BIO-07` Ajouter des usages aux sous-produits organiques (biocarburants, génération de Source Ars Nouveau, substrats Botania).
- [ ] `BIO-08` Valider que la bio-industrie, l'ADN et HNN alimentent réellement l'industrie principale et l'endgame sans créer de bypass.

---

## 7. Exploration et combat

- [ ] `EXP-01` Intégrer **L'Ender's Cataclysm** (et arbitrer l'ajout éventuel d'une unique dimension secondaire, ex. Twilight Forest ou Aether).
- [ ] `EXP-02` Définir des motifs clairs d'exploration : échantillons uniques, structures, minerais ou catalyseurs de recherche.
- [ ] `EXP-03` Relier les boss aux modèles de données **Hostile Neural Networks** et à la recherche **Entropic Research** : un affrontement marquant débloque la simulation/synthèse durable, pas 50 kills manuels.
- [ ] `EXP-04` Équilibrer les récompenses, armes et armures de boss pour ne pas sauter de paliers technologiques.
- [ ] `EXP-05` Vérifier la worldgen, les intersections de structures et le temps de génération.
- [ ] `EXP-06` Garantir la viabilité multijoueur : ressources non uniques ou réobtenables, pas de blocage si un boss a déjà été vaincu par une autre équipe.
- [ ] `EXP-07` Créer des quêtes d'exploration FTB Quests indiquant clairement les débouchés industriels et scientifiques de chaque découverte.

---

## 8. Recherche, équilibrage et économie

### 8.1 — P1 · Mécanique de recherche (cœur d'*Entropic Research*)

- [x] `RES-01` Définir la boucle de recherche : échantillons → analyse serveur → déblocage persistant (`ResearchDefinition`, `ERResearches`).
- [x] `RES-02` Créer le premier banc de recherche (`research_bench`, GUI, sélection de nœud, analyse serveur) avec progression persistante (`ResearchSavedData`).
- [ ] `RES-03` Créer les postes de caractérisation : analyseur chimique, séquenceur ADN (Productive Bees), banc électronique et analyseur arcanique (Botania & Ars Nouveau).
- [ ] `RES-04` Lier les expériences à de vraies chaînes de production et non à de simples minuteries d'attente.
- [ ] `RES-05` Distinguer recherches obligatoires (gates) et optimisations facultatives (meilleur rendement, recyclage, vitesse).
- [ ] `RES-06` Développer une interface claire d'arbre de recherche indiquant prérequis, entrées et débouchés.
- [x] `RES-07` Empêcher les softlocks si un bloc de recherche est détruit ou déplacé (stockage persistant dans l'Overworld via `ResearchSavedData`).
- [x] `RES-08` Connecter la validation des recherches aux Advancements vanilla (`ResearchCompletedTrigger`, `ERAdvancementProvider`) pour synchronisation directe avec FTB Quests.
- [ ] `RES-09` Tester sauvegarde, redémarrage et migration de l'état des recherches.

### 8.2 — P1 · Économie des ressources et balance

- [ ] `BAL-01` Construire une nomenclature centrale des matériaux, grades et prérequis de production.
- [ ] `BAL-02` Documenter coût, débit, énergie, encombrement, durée et sous-produits des machines.
- [ ] `BAL-03` Mettre au point un script d'analyse des chaînes de recettes et besoins cumulés (Python facultatif) pour détecter les explosions de coûts.
- [ ] `BAL-04` Estimer les ressources par craft cible, puis simuler leur débit à l'échelle d'usine.
- [ ] `BAL-05` Quantifier les étapes manuelles par chapitre ; prioriser leur automatisation.
- [ ] `BAL-06` Vérifier que les voies alternatives pour un même produit offrent un vrai arbitrage (énergie, espace, réactifs, ADN/HNN vs chimie).
- [ ] `BAL-07` Maintenir une demande récurrente pour les matériaux et composants des anciens paliers jusqu'à T10.
- [ ] `BAL-08` Assurer l'équilibre de chaque boucle de recyclage, catalyseur, ruche génétique et simulation HNN.
- [ ] `BAL-09` Rejeter les temps d'attente gratuits ; la vitesse doit venir de la mise à l'échelle et de l'optimisation.
- [ ] `BAL-10` Tester le rythme sur deux profils : joueur très optimisé et joueur progressant tranquillement.
- [ ] `BAL-11` Recalibrer les quantités selon le ressenti de playtest plutôt que sur un objectif d'heures figé.

### Exemple de convergence à prototyper

```mermaid
flowchart TD
    O[Métallurgie T0-T1] --> W[Silicium pur et wafer T4]
    P[Pétrochimie T3] --> R[Résines et solvants]
    C[Chimie T3] --> D[Dépôt et dopage]
    DNA[ADN Bees & Données HNN] --> CAT[Catalyseurs bio-quantiques]
    B[Botania & Ars Nouveau] --> S[Substrat imprégné Mana/Source]
    W --> M[Lithographie et assemblage]
    R --> M
    D --> M
    CAT --> M
    S --> M
    M --> T[Microprocesseur technomagique T5]
    T --> A[Addons AE2 & contrôle industriel]
    T --> Q[Contrôle nucléaire & draconique]
```

- [ ] `BAL-12` Démontrer cette chaîne dans un prototype jouable, avec une recette de démarrage et un usage récurrent.
- [ ] `BAL-13` Vérifier qu'accélérer une branche déplace sainement le goulot d'étranglement vers une autre sans jamais bloquer définitivement.

---

## 9. T9–T10 : Draconic Evolution, Avaritia et objectif ultime

### T9 · Convergence, draconique et chaotique — P1

- [ ] `DRAC-01` Définir les prérequis de découverte du draconium et sa voie de production durable (espace, ADN/HNN, raffinage haute énergie).
- [ ] `DRAC-02` Lier le draconium purifié aux chaînes extraterrestres (T8), nanoélectroniques (T7) et magiques (Botania/Ars Nouveau).
- [ ] `DRAC-03` Inventorier et remanier les recettes de Draconic Evolution réellement disponibles dans la version choisie.
- [ ] `DRAC-04` Intégrer composants draconiques, Fusion Crafting et stockages d'énergie sans court-circuiter les paliers précédents.
- [ ] `DRAC-05` Assurer une automatisation fiable du Fusion Crafting (via AE2 / LaserIO / API existante).
- [ ] `DRAC-06` Créer stabilisateur de matière chaotique, matériaux de confinement et capteurs quantiques.
- [ ] `DRAC-07` Adapter l'accès au contenu chaotique et aux récompenses de combat (intégration HNN une fois maîtrisé).
- [ ] `DRAC-08` Tester les mégastructures énergétiques, leur consommation et la demande permanente sur les anciennes usines.

### T10 · Avaritia et mégastructure *Beyond Entropy* — P1/P2

- [ ] `AVA-01` Vérifier la version d'Avaritia (ou port retenu) et ses points d'intégration.
- [x] `AVA-02` Définir des singularités représentatives des vraies branches du pack (`singularity_metallurgy`, `chemistry`, `microelectronics`, `arcana`, `genetics`, `simulation`, `nuclear`, `orbital` assemblées dans l'`omniversal_archive` 9×9).
- [ ] `AVA-03` Associer chaque singularité à un produit élaboré (pas à un volume absurde d'items triviaux) et rendre sa synthèse automatisable.
- [ ] `AVA-04` Calibrer le nombre de singularités et leurs quantités uniquement après test de débit réel.
- [ ] `AVA-05` Concevoir les recettes de neutronium/Infinity en reliant productions anciennes et composants draconiques.
- [ ] `AVA-06` Vérifier les performances de compression (aucune entité au sol ni mise à jour lourde par unité).
- [ ] `END-01` Définir la victoire v1 : mégastructure originale activée et stabilisée + récompenses post-game (items ultimes/créatifs pour continuer l'usine).
- [ ] `END-02` Concevoir l'architecture de la mégastructure *Beyond Entropy* : cœur, confinement, injecteurs, contrôleurs et ports multi-branches.
- [ ] `END-03` Définir les recettes des modules à partir de toutes les industries, sans ingrédients jetables.
- [ ] `END-04` Fournir guide d'assemblage visualisable et diagnostic précis des modules ou flux manquants.
- [ ] `END-05` Exiger un débit soutenu de matière, énergie, Mana/Source et composants ultimes pour charger, stabiliser et activer l'installation (états de progression clairs).
- [ ] `END-06` Produire modèle 3D, animations et effets de fin originaux, optimisés et configurables.
- [ ] `END-07` Valider la fin via une vraie partie ou une simulation reproduisant les débits d'une usine réaliste.

---

## 10. Quêtes (FTB Quests), documentation et expérience joueur

**FTB Quests** est la colonne vertébrale pédagogique de *Beyond Entropy*. Les quêtes accompagnent chaque jalon dès M1 et exploitent les fonctionnalités natives de FTB Quests (détection d'items, fluides, énergie, dépendances, progression d'équipe) complétées par des **Advancements vanilla** émis par **Entropic Research** (multiblock formé, recherche terminée, étape clé validée).

> Principe : guider la destination, pas imposer une unique solution.

### 10.1 — P0/P1 · Implémentation du livre de quêtes et documentation

- [x] `QST-01` Mettre en place **FTB Quests** (`pack/config/ftbquests/quests/`) bilingue EN/FR : **552 quêtes artisanales dans 22 chapitres** (3 groupes) avec **récompenses XP/items équilibrées**, progression complète **T0 → T12** (*Accueil & Guides Skyblock*, *T0* à *T12 Beyond Entropy* + Cobblegen Galore, Upgrades, Séquenceur ADN, 8 Singularités & Artéfacts Créatifs) + 8 branches dédiées, validées à 0 erreur.
- [ ] `QST-02` Construire une page d'accueil orientant vers le palier en cours et les branches transversales accessibles (Magie, ADN/Bees, HNN, Exploration).
- [ ] `QST-03` Distinguer visuellement 4 types de quêtes : découverte, tutoriel machine, progression obligatoire et défi optionnel.
- [ ] `QST-04` Écrire le fil conducteur complet de T0 à T10 ainsi que les branches transversales (Botania, Ars Nouveau, ADN/Bees, HNN, Exploration).
- [ ] `QST-05` Pour chaque machine ou multiblock d'**Entropic Research**, expliquer son rôle, ses ports, son énergie, son montage, une recette d'essai et son automatisation.
- [ ] `QST-06` Pour chaque ressource importante, indiquer son origine, son premier usage et les paliers futurs qui la réutiliseront.
- [ ] `QST-07` Privilégier la détection de production plutôt que la consommation d'objets (sauf exceptions clairement justifiées) ; éviter d'exiger de casser une infrastructure utile.
- [ ] `QST-08` Exploiter les Advancements d'**Entropic Research** pour valider formation de multiblocks, recherches complétées et jalons majeurs.
- [ ] `QST-09` Rédiger dans un ton scientifique, drôle et concis : titres mémorables, texte court, astuces utiles, zéro remplissage.
- [ ] `QST-10` Ajouter des quêtes de dépannage courantes (sortie pleine, manque d'énergie, canaux AE2, configuration de ports).
- [x] `QST-11` Concevoir des récompenses utiles qui ne permettent jamais de sauter le palier suivant (XP graduée par tier sur les 552 quêtes + récompenses de jalons QoL/Upgrades).
- [ ] `QST-12` Documenter les changements majeurs par rapport aux recettes par défaut des mods (AE2, Mekanism, Botania, Ars Nouveau, Bees, HNN).
- [ ] `QST-13` Tester les quêtes avec un joueur découvrant **Entropic Research** sans aide orale ; corriger chaque point de friction.
- [ ] `QST-14` Tester synchronisation d'équipe, validation rétroactive, reconnexion et migration des quêtes.
- [ ] `QST-15` Maintenir les quêtes à jour à chaque ajout de machine/recette et vérifier les références cassées avant chaque build.
- [x] `QST-16` Support bilingue natif **`en_us` + `fr_fr` en parallèle** pour le mod (`ERLanguageProvider`) et le modpack (`pack/kubejs/assets/beyond_entropy/lang/`) *(identité visuelle icône/bannière/wiki à venir)*.

### 10.2 — Chapitres principaux (T0–T10, titres modifiables)

| Palier | Titre du chapitre | Branches parallèles associées |
|---|---|---|
| **T0** | From Dust | Stockage & bases |
| **T1** | Under Pressure | Début Botania / exploration |
| **T2** | Digital Dawn | AE2 base + autocrafting initial, début Ars Nouveau |
| **T3** | Molecular Architecture | Début ADN (Productive Bees) & HNN |
| **T4** | Silicon Dreams | AE2 câbles denses / P2P, recherche avancée |
| **T5** | ARCANA & The Autonomous Age | Addons AE2 + Magie industrielle (Botania & Ars Nouveau) |
| **T6** | A Star of Your Own | Nucléaire, énergie haute capacité |
| **T7** | Beneath the Nanometer | Technomagie avancée & ADN/HNN haut tier |
| **T8** | Beyond the Horizon | Spatial (Ad Astra) & Quantique |
| **T9** | Ascension & Taming Chaos | Draconic Evolution & Chaotique |
| **T10** | Beyond Entropy | Avaritia & Mégastructure finale |

### 10.3 — Premières idées de quêtes

| Quête | Objectif | Ce que le joueur apprend |
|---|---|---|
| Ironically, Progress | Produire son premier lingot au four métallurgique | Métallurgie de base, combustible et moules |
| Underpaid, Under Pressure | Alimenter une presse à vapeur | Chaudière, vapeur et transfert via tuyaux |
| Where Did I Put That? | Monter un réseau ME avec premier autocrafting | Stockage numérique, canaux et Pattern Providers |
| Definitely Ethical Genetics | Séquencer son premier gène d'abeille | Recherche ADN et intégration Productive Bees |
| Simulated Violence | Générer sa première prédiction HNN | Automatisation des drops de mobs sans farm manuel |
| It's Just Sand, Right? | Fabriquer un premier circuit intégré | Étapes de fabrication d'un wafer en salle blanche |
| Peer Review Pending | Fabriquer un microprocesseur technomagique | Convergence industrie, Botania, Ars Nouveau et ADN |
| The Sun Wasn't Enough | Stabiliser un réacteur de fusion | Production massive, demande énergétique et stabilité |
| A Completely Reasonable Amount of Resources | Produire une première singularité élaborée | Passage à l'échelle industrielle endgame |
| Beyond Entropy | Activer et stabiliser la mégastructure finale | Maîtrise soutenue de toutes les branches du pack |

---

## 11. Performances, qualité et publication

### P0/P1 · Performance

- [ ] `PERF-01` Définir configuration de référence, budgets CPU/mémoire et protocole de benchmark (client + serveur dédié).
- [ ] `PERF-02` Mesurer temps de tick serveur (MSPT), mémoire, pauses GC et FPS ; ne jamais juger la perf serveur au FPS seul.
- [ ] `PERF-03` Benchmarker une machine vide, active et bloquée.
- [ ] `PERF-04` Benchmarker multiblocks et usines à petite, moyenne et grande échelle.
- [ ] `PERF-05` Éviter scan global des blocs, recherche exhaustive de recettes et synchronisation réseau à chaque tick.
- [ ] `PERF-06` N'exécuter calculs et mises à jour réseau que lorsque l'état change ; agréger les transferts.
- [ ] `PERF-07` Comparer Pipez, câbles Mekanism et LaserIO en charge pour identifier les limites réelles.
- [ ] `PERF-08` Éviter les doublons de données persistantes et les giga-inventaires d'objets dans les structures.
- [ ] `PERF-09` Profiler avec Spark et outils JVM sur un monde de test reproductible.
- [ ] `PERF-10` Tester ModernFix et FerriteCore isolément ; mesurer gains et éventuelles régressions.
- [ ] `PERF-11` Vérifier que la mégastructure finale et une usine T10 restent fluides en serveur dédié.

### P0/P1 · Tests fonctionnels et sécurité des sauvegardes

- [ ] `QA-01` Créer tests de conservation des ressources : aucune duplication ni perte hors mécanismes prévus.
- [ ] `QA-02` Tester recettes invalides, entrées incompatibles, sorties pleines et réservoirs saturés.
- [ ] `QA-03` Tester coupure d'énergie, pause, arrêt et rechargement du monde.
- [ ] `QA-04` Tester rotation, démontage, explosions et reformation des multiblocks.
- [ ] `QA-05` Tester redstone, menus concurrents (deux joueurs), et automatisation simultanée (AE2 + tuyaux).
- [ ] `QA-06` Tester passage de frontière de chunks, chargement partiel et transport interdimensionnel.
- [ ] `QA-07` Construire un validateur du graphe de recettes (cycles bloquants, ingrédients orphelins, recettes inaccessibles).
- [ ] `QA-08` Auditer exploits de tags, démonteurs, recyclage, loot, abeilles et modèles HNN.
- [ ] `QA-09` Tester génération de monde neuf et migration de mondes entre versions.
- [ ] `QA-10` Tester installation propre chez un testeur indépendant, sans outils de développeur.
- [ ] `QA-11` Maintenir une checklist de régression à rejouer avant chaque jalon publié.
- [ ] `QA-12` Faire un playtest sans commandes de chaque palier ; consigner durée, frustrations et blocages.

### P2 · Publication et communauté

- [ ] `REL-01` Définir les canaux de distribution (CurseForge / Modrinth) selon licences retenues.
- [ ] `REL-02` Préparer manifeste client, pack serveur, documentation et configuration recommandée.
- [ ] `REL-03` Mettre en place un canal simple de remontée de bugs et un serveur de test si utile.
- [ ] `REL-04` Publier changelogs, feuille de route et liste des incompatibilités connues.
- [ ] `REL-05` Organiser alpha privée, beta ouverte et validation stable.
- [ ] `REL-06` Définir une politique claire de mises à jour et de conservation des sauvegardes.
- [ ] `REL-07` Archiver une version jouable de chaque jalon publié.

---

## 12. Plan de livraison réaliste

| Jalon | Livrable | Critère de sortie |
|---|---|---|
| **M0 — Fondation** | Version/loader verrouillés, manifeste, repo, squelette **Entropic Research** | Client et serveur démarrent proprement avec les mods du prototype |
| **M1 — Vertical slice** | Four, broyeur, chaudière, 1er multiblock (haut-fourneau), tuyaux (Pipez/Mekanism), banc de recherche, quêtes T0–T1 | Une boucle minerai → pièces → acier automatisé fonctionne en survie avec modèles, Advancements et sauvegardes |
| **M2 — Alpha industrielle** | T0–T2, électricité, AE2 base (stockage + autocrafting initial), quêtes guidées | Un nouveau joueur monte une usine vapeur puis électrique + AE2 de base sans triche ni aide |
| **M3 — Chimie, Bio-ADN & Microélectronique** | T3–T4, chimie, wafers/salle blanche, début Productive Bees (ADN) et HNN | Une chaîne intégrée polymères → wafer → puces + séquençage ADN/HNN est automatisable |
| **M4 — Autonomie & Magie industrielle** | T5, addons AE2, Botania & Ars Nouveau intégrés, microprocesseur technomagique | Un composant clé combine réellement industrie, ADN/HNN, Botania et Ars Nouveau à grande échelle |
| **M5 — Haute énergie & Nano** | T6–T7, fission/fusion, nanotechnologies | Réacteurs et procédés avancés équilibrés, stables et indispensables |
| **M6 — Espace & Quantique** | T8, Ad Astra, accélérateur, liaisons interplanétaires | Ressources extraterrestres et quantiques automatisées durablement |
| **M7 — Endgame** | T9–T10, Draconic Evolution, Avaritia et mégastructure *Beyond Entropy* | Chaîne finale jouable et validée de bout en bout |
| **M8 — Stable** | Finitions art/quêtes, benchmarks serveur, équilibrage global et publication | Partie complète reproductible et pack serveur validé |

> Les branches Botania, Ars Nouveau, Productive Bees (ADN) et HNN sont amorcées dès M2–M3, même si leur mise à l'échelle industrielle arrive en M4.

### Première vraie phase de travail (ordre proposé)

1. ~~Verrouiller la version Minecraft et le loader (`SET-01`–`SET-04`)~~ → **1.21.1 + NeoForge** validé.
2. Monter le dépôt et le projet Gradle d'**Entropic Research** (`entropic_research`) et tester l'instance de référence (`SET-07`–`SET-08`, dont *Botania Revived*).
3. Développer le format de recettes data-driven et une première machine mono-bloc (transfert items + FE + GUI lisible).
4. Développer le premier multiblock (haut-fourneau) avec son guide de construction visuel et un Advancement de formation.
5. Modéliser et animer ces deux machines avec une direction visuelle reproductible.
6. Brancher la boucle T0–T1 avec Pipez ou Mekanism et écrire le premier chapitre complet dans **FTB Quests**.
7. Faire un premier benchmark MSPT en serveur dédié.
8. Valider l'intégration AE2 (stockage + autocrafting de base en T2), un premier prototype de recherche ADN (Bees) et une première passerelle Botania/Ars Nouveau avant de produire des dizaines de recettes.
9. Faire tester cette tranche verticale à un joueur externe et ajuster le framework avant d'étendre le contenu.

### Definition of done d'une machine / d'un procédé

- [ ] Identifiants, matériaux et recettes cohérents avec les gates T0–T10.
- [ ] Modèle, texture, icône, animation et sons nécessaires intégrés.
- [ ] GUI lisible ; débit, progression, entrées/sorties et cause exacte de blocage compréhensibles.
- [ ] Automatisation propre avec Pipez/Mekanism, LaserIO et AE2.
- [ ] Aucune duplication, perte imprévue ni crash en sauvegarde/rechargement.
- [ ] Coûts et performances mesurés sur la configuration de référence.
- [ ] Intégration JEI/EMI + Jade et quête FTB Quests rédigée.
- [ ] Utilisation durable dans au moins une chaîne ultérieure ou une vraie niche de production.

### Décisions validées et restantes

- [x] Nom du modpack : **Beyond Entropy**.
- [x] Nom du mod maison : **Entropic Research**.
- [x] Plateforme : **Minecraft 1.21.1 + NeoForge (Java 21)**, avec **Botania Revived** et **Re:Avaritia** / **AvaritiaNeo**.
- [x] Paliers v1 : grille resserrée **T0–T10** (11 paliers).
- [x] Progression AE2 : stockage + autocrafting de base dès **T2**, montée en gamme T3–T4, addons AE2 en **T5**.
- [x] Magie v1 : **Botania** (*Botania Revived*) et **Ars Nouveau** uniquement.
- [x] Bio-industrie & ressources : **Productive Bees** (axe recherche ADN) + **Hostile Neural Networks** (axe simulation de données/boss).
- [x] Logistique & quêtes : câbles/tuyaux via **Pipez** ou **Mekanism** (pas de convoyeurs 3D maison en v1) ; quêtes via **FTB Quests** + Advancements vanilla.
- [x] `modid` et package d'**Entropic Research** : `entropic_research` / `com.beyondentropy.entropicresearch`.
- [x] Visualiseur de recettes principal : **EMI** (plugin natif + `localRuntime` en dev).
- [ ] Choix final entre **Re:Avaritia** et **AvaritiaNeo**, et entre doublons mineurs (Pipez vs câbles Mekanism, XNet vs Modular Routers, dimension secondaire éventuelle).
- [ ] Profondeur exacte du système de séquençage ADN (Productive Bees) et de l'arbre de recherche.
- [ ] Nombre final de singularités et calibrage de la durée réelle en playtest.

---

## 13. Parking / Extensions futures (Post-v1)

> Bonnes idées volontairement sorties du chemin critique v1 pour garantir que le pack sorte et soit fun. À piocher uniquement une fois la boucle principale solide.

- **Convoyeurs 3D physiques & système ferroviaire maison** (simulation par files compactes, splitters, congestion visuelle).
- **Câbles d'énergie maison avec pertes et tension**.
- **Déclencheurs de quêtes dynamiques temps réel** (mesure de débit soutenu sur durée, boucles fermées vérifiées automatiquement, stabilité d'alimentation).
- **Vieillissement et fiabilité des composants électroniques** en mécanique R&D optionnelle.
- **Création d'une nouvelle dimension générée en T10** lors de l'activation de la mégastructure *Beyond Entropy* (avec gestion complète des sauvegardes et prévention des dimensions orphelines).
- **Mods magiques additionnels** si un besoin réel apparaît après v1 (Blood Magic si port officiel 1.21.1, Occultism, Nature's Aura, Forbidden & Arcanus).
- **Dimensions / exploration supplémentaires** (Aether, Bumblezone, Twilight Forest si non retenu en v1).
- **Écran dédié de statistiques globales d'usine**.

---

**L'idée directrice :** le joueur ne traverse pas vingt mods l'un après l'autre. Il construit un système industriel qui devient toujours plus complexe et réutilise ses fondations. La difficulté provient des interactions entre industrie, génétique ADN, simulation et magie — et **Entropic Research** en est le langage commun.
