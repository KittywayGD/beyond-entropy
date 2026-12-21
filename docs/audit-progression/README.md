# Beyond Entropy · Audit de progression T0–T12

**État du 21 décembre 2026 · Skyblock en survie, sans commandes, instance complète.** La campagne ne peut pas se terminer telle quelle. Deux obstacles indépendants sont certains, la quête du quartz T1 et la recette du contrôleur T12. Deux autres menacent le premier décollage et la première table Avaritia. Les corriger dans cet ordre permet de tester les chapitres intermédiaires sans attendre une partie complète.

[Inventaire des 552 quêtes](quetes.csv) · [397 opérations KubeJS et leurs arguments](operations.csv)

Les numéros de script désignent les préfixes dans [server_scripts](../../pack/kubejs/server_scripts). Les codes courts de quêtes désignent les quatre derniers chiffres des identifiants commençant par `200000000000`. Les fichiers CSV conservent les identifiants complets, avec un préfixe Q- pour éviter les arrondis des tableurs.

## 1. Blocages à traiter en premier

| Priorité | Preuve et portée | Correction proposée et test de sortie |
|---|---|---|
| P0 confirmé · T1 | [Tâche 0121](../../pack/config/ftbquests/quests/chapters/t1_under_pressure.snbt#L704) demande 16 `minecraft:nether_quartz`. Le jeu l'a enregistré sous `ftbquests:missing_item`. 0106 exige 0121. **242 quêtes en dépendent**, dont la fin. Les machines restent utilisables. | Mettre `minecraft:quartz`. Conserver les ID de quête et tâche. Vérifier 16 quartz et 32 redstone puis la validation de 0106 après 0122. Contrôler aussi les fichiers SNBT réécrits dans l'instance. |
| P0 confirmé · T12 | [11 L735](../../pack/kubejs/server_scripts/11_expert_t6_t12_endgame.js#L735) met `molecularmanipulator:compact_singularity_hub` au centre du contrôleur. OmniSequence 21.3.1.3 le réserve explicitement au créatif et aux commandes dans son guide embarqué `items-blocks-machines/compact_singularity_hub.md`. Aucune fabrication ni récompense trouvée. La recette ER d'origine est retirée L712. | Employer `molecularmanipulator:event_horizon_singularity_hub`, déjà demandé [au T11](../../pack/config/ftbquests/quests/chapters/t11_event_horizon.snbt#L86). Tester le coût d'un second exemplaire si le premier sert déjà. Fabriquer le contrôleur 9×9, former la structure et produire le premier cristal. |
| P0 probable · T7–T8 | Le [générateur Skyblock](../../mod/src/main/java/com/beyondentropy/entropicresearch/skyblock/SkyblockChunkGenerator.java#L71) supprime les structures et la décoration. Le pétrole Ad Astra vient de puits océaniques. Seule entrée de raffinerie trouvée, le tag fluide `ad_astra:oil`. La fusée accepte aussi le cryocarburant, mais le Cryo Freezer demande **6 plaques d'ostrum**, normalement après le premier vol. L'abeille d'ostrum exige déjà son bloc. Aucun approvisionnement prévol trouvé. | Ajouter une production renouvelable de pétrole au T7, par exemple par distillation, et l'expliquer avant 0803. Depuis une île sans ressources spatiales, obtenir 6 000 mB de carburant ordinaire pour l'aller-retour ou démontrer une autre voie. L'instance demande 3 000 mB par lancement, ou 1 000 mB en cryogénique. |
| P0 probable · T9 | [11 L460–470](../../pack/kubejs/server_scripts/11_expert_t6_t12_endgame.js#L460) demande un `minecraft:sculk_catalyst` pour la première table Sculk. Sa recette `minecraft:sculk_catalyst` exige une table Avaritia de niveau 1, celle qu'on cherche à construire. Même problème pour le sculk depuis les éclats d'écho. Le monde vide ne génère pas de Deep Dark exploitable par la voie normale. HNN propose le catalyseur via le Warden, mais il faut amorcer le modèle. | Ajouter une recette pré-table via un procédé T8–T9 ou remplacer le catalyseur par des éclats d'écho issus de la nucléosynthèse Mekanism. Exiger une démonstration du premier catalyseur sans table ni modèle Warden préchargé. |
| P0 conditionnel · recherches | [ResearchBenchBlockEntity L195–202](../../mod/src/main/java/com/beyondentropy/entropicresearch/research/ResearchBenchBlockEntity.java#L195) marque la recherche terminée même si le propriétaire est absent. Le déclencheur d'advancement exige sa présence. La relance est ensuite refusée L127. Aucune resynchronisation trouvée. | Sur serveur, laisser le chunk actif avec un autre joueur, se déconnecter pendant l'analyse, revenir après la fin. Réattribuer à la connexion les advancements correspondant aux recherches terminées, de façon idempotente. |
| P1 confirmé · branche Bees | [Productive Bees L29, 389, 805](../../pack/config/ftbquests/quests/chapters/productive_bees.snbt#L29) contient trois autres `missing_item` effectifs. 6001 `guide_book` a 25 descendants, 600D `honey_treat_genetic` en a un et 601A `cryo_stasis` aucun. Les périmètres se recouvrent. | Pour 6001, utiliser `patchouli:guide_book` avec le composant `patchouli:book = productivebees:guide`, ou une tâche de lecture. Pour les deux autres, capturer dans l'éditeur les piles réelles avec leurs composants. Ne pas remplacer un objectif génétique par un simple objet générique sans revoir le texte. |
| P1 risque · T3 | [0309 L413](../../pack/config/ftbquests/quests/chapters/t3_molecular_architecture.snbt#L413) et 6002 exigent `productivebees:sturdy_bee_cage`. Aucune recette directe trouvée. Le JAR contient du butin de village et un cadeau de héros du village pour apiculteur. 0309 a 188 descendants. | Vérifier les échanges du villageois apiculteur en survie et documenter la voie. Sinon admettre la cage normale ou fabriquer la version renforcée en T3. |

Les deux risques Skyblock restent à reproduire. Une mécanique Java, un échange ou une dimension secondaire peuvent fournir une ressource absente des recettes JSON. Les quatre objets manquants de FTB Quests sont en revanche visibles dans la sauvegarde des définitions de l'instance et dans les erreurs de chargement.

## 2. Parcours des treize paliers

Les quêtes de collecte ne verrouillent pas les établis. Une fabrication demandée avant son explication est généralement réalisable en avance si ses ingrédients sont accessibles. Activer ensuite un verrou strict sans réordonner ces quêtes créerait de vrais cycles.

| Palier | Diagnostic et ordre recommandé |
|---|---|
| T0 | Le marteau du coffre, le tamis manuel sans FE, la terre et la lave permettent l'amorçage sur le papier. Gravier pour fer, cuivre et étain, poussière pour argile et redstone. Séparer les deux recettes de broyage du sable. Tester le coffre de sortie plein et la consommation FE. |
| T1 | Corriger 0121. La fonte reste utile à la recherche, mais **l'acier peut venir d'Ad Astra** avant le haut-fourneau ER. Décider si cette voie est volontaire. |
| T2 | Le contrôleur a deux recettes. L'acier énergisé réclame déjà manacier et gemme de Source. Présenter ces bases avant 0217 et le contrôleur expert. **021F exige une cellule 16k** et bloque 0210. Son composant 16k demande du polymère T3 et un cristal Blazing [10 L314](../../pack/kubejs/server_scripts/10_expert_t1_t5_crossmod.js#L314). Déplacer le 16k après 0304 ou exiger une 4k. |
| T3 | Le réacteur chimique est fabricable en amont avec moteur, circuit, acier, verre et seau. Il permet de sortir de l'inversion T2. Sécuriser la cage renforcée. Les voies de séquençage ER contournent plusieurs ingrédients Bees. |
| T4 | Solvant → distillation → résine et lubrifiant → salle blanche est cohérent sur les entrées. **0412 et 041A exigent le Crystal Assembler**. Son Machine Frame demande le substrat arcanique de 0508 et un cristal Spirited [10 L702](../../pack/kubejs/server_scripts/10_expert_t1_t5_crossmod.js#L702). La voie OmniSequence dépend elle-même de technologie tardive. Déplacer les deux exigences en T5. |
| T5 | La chambre de convergence peut fournir le substrat avant la validation FTB du T4. Après suppression de l'ancienne Reaction Chamber, présenter la PRC Mekanism avant 050E, aujourd'hui demandée en 0606. Fermer les variantes Nitro et mana créatif si le coût expert est obligatoire. |
| T6 | Le blindage demande du HDPE dès [08 L11](../../pack/kubejs/server_scripts/08_t6_nuclear_criticality.js#L11), donc avant la fission 0604 et avant 0702. Expliquer PRC, éthylène et HDPE plus tôt. Le SPS exige la cellule plasma, fabriquée avec des actinides sans antimatière. L'amplification 1 → 2 ne fournit pas la première pastille. Tester cristallisation après SPS. |
| T7 | Les wafers photoniques puis le nanoprocesseur passent par le catalyseur d'antimatière. La NASA Workbench demande aussi ExtendedAE et AdvancedAE. Valider le carburant ici. Le contrôleur de fabrication OmniSequence est déjà obligatoire en 0616 malgré l'intitulé T7 du script 04. |
| T8 | Avancer la puce cryogénique 080A avant la fusée 3 de 0805 et l'alliage 0809 avant la fusée 4 de 0806. Les Ice Shards existent aussi sur la Lune et Mars, et la calorite sur Vénus. La recette de puce [09 L64](../../pack/kubejs/server_scripts/09_t7_to_t12_endgame.js#L64) utilise l'éclat et du solvant, pas le seau décrit en 0807. Le Crafting Core 080C consomme déjà des Draconium Cores présentés en 0902. |
| T9 | Présenter Ignitium avant le Wyvern Core, la bobine 0906 avant 0904, puis le stabilisateur 0908 et le Star Marrow Crystal avant 0907. Les réplications Cataclysm [10 L809–849](../../pack/kubejs/server_scripts/10_expert_t1_t5_crossmod.js#L809) exigent un exemplaire initial. Vérifier Ignis, Netherite Monstrosity et Ender Golem dans leurs dimensions. Sécuriser le sculk et présenter Crystal Matrix avant le collecteur 090D. |
| T10 | Le compresseur 0A03 exige le cube logique 0A07 [11 L616](../../pack/kubejs/server_scripts/11_expert_t6_t12_endgame.js#L616). Faire d'abord collecteur → neutronium → wafer → cube → compresseur → singularité éternelle. Le moteur 0A04 demande le mainframe 0A05. Inverser les deux. Vérifier les singularités générées dynamiquement et les ingrédients alimentaires du ragoût, dont la cosse de plante carnivore. L'œuf de renifleur a une recette Avaritia de niveau 1. |
| T11 | La matrice T10 entre dans le catalyseur d'infini, puis l'éclat d'horizon, puis le lingot. Pas de dépendance directe du catalyseur au lingot dans la nouvelle recette. Fermer la conversion des pépites via OmniSequence. |
| T12 | Changer le hub. **0C06 décrit encore la recette supprimée dans les deux langues**. [12 L298–332](../../pack/kubejs/server_scripts/12_expert_dna_subcomponents_singularities.js#L298) exige la table extrême, les huit singularités et un cristal. Ajouter 0C05 comme prérequis de 0C06. Pour un cœur, prévoir deux archives et deux cristaux supplémentaires, donc quatre cristaux au total avant la recherche finale qui en demande encore un. 0C09 ne vérifie que la campagne principale, avec 172 ancêtres sur 551 autres quêtes. Renommer « Campagne terminée » ou ajouter une quête de complétion intégrale. |

## 3. Recettes concurrentes et contournements

### Les cinq anciennes recettes qui survivent

Dans KubeJS **2101.7.2-build.381**, `RecipesKubeEvent.remove` passe par `forEachRecipe`. L'inspection du bytecode de cette version montre que les filtres par ID et par sortie parcourent `originalRecipes`. Les ajouts en cours sont dans `addedRecipes`. Un second script qui retire une recette ajoutée lors du même événement ne l'atteint donc pas. Le journal annonce bien les **186 ajouts** émis par les scripts. Les 186 ID sont distincts. Il s'agit ici de chemins de fabrication concurrents.

| Sortie | Ancienne → expert | Ce qu'évite la première voie |
|---|---|---|
| ME Controller | 02 L33 → 10 L255 | Acier énergisé Powah et bloc de gemmes de Source. La première recette garde le Fluix. |
| Reaction Chamber | 06 L105 → 10 L724 | PRC, réacteur chimique, châssis ExtendedAE et cristal Spirited. Le processeur T5 reste requis. |
| Quantum Core | 06 L118 → 10 L757 | Lingot de Gaïa et prédiction de l'End. |
| Fusion Reactor Controller | 08 L109 → 11 L105 | Corne de la Monstruosité. Le cadre de fusion reste nécessaire. |
| Draconium Core | 11 L301 → 12 L154 | La poussière draconique des abeilles suffit au lieu du brin génomique. Le retrait par ID en 12 L153 rate l'ajout du 11. |

**Correction commune.** Définir une seule recette par sortie dans le profil complet. Garder les anciennes dans une branche de secours exclusive si le profil réduit en a besoin. Après rechargement, rechercher les deux ID de chaque paire dans EMI ou dans le gestionnaire serveur et essayer la grille ou le procédé le moins cher. Ne pas supprimer toutes les recettes d'un matériau sans préserver les décompressions.

### Huit modifications d'ingrédients inefficaces

Six appels de [12 L97–151](../../pack/kubejs/server_scripts/12_expert_dna_subcomponents_singularities.js#L97) visent des ajouts du même événement. Appliquer le changement au moment de créer la recette.

| Recette à éditer | Ingrédient actuel → voulu |
|---|---|
| 10 L285 · Molecular Assembler | Moteur → piston industriel |
| 10 L581 · Powered Centrifuge | Moteur → pompe de précision |
| 10 L472 · PRC | Dynamic Tank → pompe de précision |
| 11 L62 · SPS Casing | Cellule plasma → bobine quantique |
| 11 L211 · Calorite Engine | Alliage orbital → émetteur stellaire |
| 11 L333 · Crafting Core | Draconium Core → émetteur stellaire. Vérifier si remplacer **toutes** les occurrences est voulu. |

Deux autres appels ciblent un ingrédient absent de la grille originale. **12 L122** cherche `ae2:quartz_glass` dans `extendedae:crystal_assembler`, qui contient notamment un réservoir Sky Stone et un processeur logique. **10 L714** cherche `#c:ingots/iron` dans `extendedae:assembler_matrix_frame`, composé de lapis, châssis et quartz. Définir explicitement les deux grilles voulues. Le commentaire du script 12 mentionne aussi le Basic Injector, sans substitution correspondante. L'annexe signale en outre 15 substitutions sur des recettes originales également ciblées par un retrait. Elles méritent un nettoyage après validation des profils réduits.

### Autres voies, par impact

| Impact | Chemin vérifiable | Décision proposée |
|---|---|---|
| Fort · T0–T1 | Générateur à charbon Ad Astra, plaques de fer au marteau, haut-fourneau vanilla et redstone → `ad_astra:etrionic_blast_furnace` → fer + charbon via `ad_astra:alloying/steel_ingot_from_alloying_iron_ingot_and_barrier`. L'acier Ad Astra appartient à `#c:ingots/steel`, accepté par le marteau ER. L'unification 00 peut aussi convertir la sortie. | Ajouter de l'acier ER ou de la fonte au four électrique, ou différer cet alliage. Tester la première plaque sans haut-fourneau ER. Ce test ne dispense pas de la quête de structure. |
| Fort · T5 → post-jeu | Dans l'instance, `botania-common.toml` active `creative`. Les recettes `botania:creative/terra_plate/creative_pool` et `botania:creative/creative_pool_extreme` ne demandent aucun cœur. Le journal client voit la variante extrême et celle du pack. Les deux variantes `creative_mana_tablet` et `creative_mana_tablet_extreme` produisent aussi une tablette créative. Le script 11 L769–781 cible d'autres ID, sous `avaritia:`. | Désactiver le module de recettes créatives ou retirer ces quatre ID Botania. Vérifier que la recette du pack subsiste et que la tablette standard reste disponible. Tester la plaque terrestre avec le Fabulous Pool, les Dragonstone Blocks, la tablette et les essences de vie. |
| Fort · T11 | Les [règles OmniSequence](../../pack/config/omnisequence-transfinite-server.toml) interdisent le lingot et le bloc mais oublient `avaritia:infinity_nugget`. `minecraft:infinity_nugget` donne 9 pépites par lingot et `minecraft:infinity_ingot_from_infinity_nugget` fait l'inverse. Après le premier lingot, la duplication de pépites contourne le coût des suivants si le hub accepte la pile standard. | Ajouter la pépite dans config, defaultconfigs et les configurations existantes concernées. Tester les trois formes. Examiner aussi la copie des stabilisateurs et contrôleurs après le premier exemplaire. |
| Fort · transversal | Le banc contrôle les prérequis entre recherches. Les accès à `ResearchSavedData` sont limités au banc et à la classe de stockage. Aucun contrôle correspondant trouvé dans les machines ou scripts de fabrication. En présence d'intrants fournis par un coéquipier, la production peut devancer les recherches. | Choisir entre recherches attestant la production et recherches obligatoires. Pour un verrou strict, contrôler une étape **postérieure** à l'échantillon requis, avec une règle d'équipe et une règle pour l'automatisation. |
| Moyen · T1–T3 | `botania:runic_altar_alt` conserve sa grille Livingrock + diamant de mana sans acier, bobine ni perle de mana de 10 L68. | Remplacer aussi l'alternative ou l'assumer. |
| Moyen · T3–T9 | `entropic_research:chemical_reaction/dna_sequencing` donne l'échantillon sans séquenceur. Les recettes ER de `dna_sequencing/` restent actives à côté de 12 L21–63. La recette du brin utilise culture + souffle de dragon au lieu de Draconic Chunk. | Définir quels produits exigent les abeilles. Garder le séquençage de début si souhaité. Retirer la voie au souffle si le Draconic Chunk est obligatoire. |
| Moyen · T5 | 06 L157 produit 4 Nitro avec Spirited, substrat, bâtons de Blaze et résine, sans étoile, élémentium ni alliage atomique de 10 L219. 06 L140 propose deux circuits ultimes sans Terrasteel ni Spirited directs de 10 L459, mais avec un processeur T5. | Traiter ces synergies comme des alternatives de coût. Elles ne prouvent pas à elles seules un saut complet de T5. Aligner les ingrédients obligatoires ou documenter les gains. |

### Collisions réelles de grilles ou de machines

- **Broyeur.** [ERRecipeProvider L95 et L271](../../mod/src/main/java/com/beyondentropy/entropicresearch/datagen/ERRecipeProvider.java#L95) associe au même sable deux procédés de broyage, poussière minérale garantie ou poussière de silicium à 50 %. La machine choisit une seule recette via `getRecipeFor`. Réserver le silicium à la laveuse L430, ou créer un sous-produit. Le marteau reste une sortie de secours pour la poussière.
- **Ruches.** [07 L55](../../pack/kubejs/server_scripts/07_skyblock_loop.js#L55) fournit un nid avec la grille vanilla de la ruche. `productivebees:nests/beehive` recoupe aussi cette grille via le tag de rayons. Polymorph est installé, mais les patrons automatisés doivent rester non ambigus. Changer la grille du nid. Un nid fabriqué ne garantit pas des abeilles.
- **End Stone.** `cobblegengalore:blockgen/end_stone` et `beyond_entropy:skyblock/blockgen_end_stone` utilisent eau, lave et le même modificateur End Stone. La seconde fixe la vitesse à 2. Garder une seule définition si cette vitesse est voulue.
- **Métaux.** Huit recouvrements potentiels des grilles 3×3 ER après expansion des tags. Pour étain, bronze et acier, les conversions pépites → lingot et lingots → bloc recoupent Mekanism avec le bon métal central. Pour l'acier, elles recoupent aussi Ad Astra. 00 unifie certaines sorties mais ne traite pas les blocs de stockage. Tester les trois métaux en grille manuelle et en autocraft, puis redécompresser. Même résultat final après unification signifie redondance plutôt que duplication de matière.

### Deux défauts du tamis automatique

Dans [EntropicSieveBlockEntity L59, L202–230](../../mod/src/main/java/com/beyondentropy/entropicresearch/skyblock/EntropicSieveBlockEntity.java#L59), le stockage NeoForge est construit avec une extraction maximale de zéro. L'appel externe `extractEnergy` renvoie donc zéro, ignoré par le code. Une fois le seuil atteint, le tamis peut travailler sans nouvelle énergie. Utiliser une consommation interne comme les autres machines et vérifier la baisse de FE câble débranché.

La présence d'un inventaire voisin suffit aussi à autoriser le traitement. Si tous les inventaires refusent le butin, le reliquat est perdu après consommation du bloc. Conserver ce reliquat dans un tampon persistant et suspendre les nouveaux cycles. Remplir le coffre, traiter un bloc puis libérer une place et vérifier la conservation du butin.

## 4. Méthode et limites

- Instance PrismLauncher Beyond Entropy, Minecraft 1.21.1, NeoForge 21.1.268. Les 13 scripts serveur étaient identiques au dépôt, le JAR installé correspondait octet pour octet au build local. Comparaison des définitions FTB avant et après leur réécriture par l'instance. Lecture uniquement, sans modifier la partie.
- Tri topologique de 552 quêtes sur 22 chapitres, 617 liens, 10 racines, aucune dépendance absente ni cycle. Les 20 tâches d'advancement ont une définition disponible. La présence d'un fichier ne garantit pas le déclenchement.
- Index local de 86 JAR de mods et du client vanilla, dont 211 recettes ER. Simulation des appels des scripts avec les mods détectés, rapprochement des ID, sorties, ingrédients, tags et grilles, puis vérification ciblée du Java, des guides et du bytecode. Les CSV sont des instantanés. Les arguments JSON sont ceux des appels de recette avant traitement interne, sans les méthodes chaînées comme le retour du seau.
- Journal KubeJS de 16 h 20, 9 394 recettes trouvées, 2 082 ignorées, 186 ajouts, 145 retraits, 43 modifications. Les filtres peuvent se recouvrir. Le « 0 failed » de KubeJS ne couvre pas les erreurs Minecraft de `productivebees:centrifuge/modularbees/honeycomb_imperial`, `avaritia:botania_mana_tablet` et `avaritia:botania_creative_pool`, ni les objets manquants de FTB. Les anciennes références Botania d'Avaritia diffèrent des recettes Botania encore actives.
- Ce contrôle couvre les treize paliers, sans partie intégrale ni export exhaustif du gestionnaire serveur après rechargement. Les recettes dynamiques, échanges, butins, dimensions, compatibilités conditionnelles et comportements d'équipe restent à tester. Les résultats concernent le profil complet. Un profil réduit peut activer d'autres branches de secours.

## 5. Ordre de validation conseillé

1. Recharger une copie de l'instance avec les corrections des ID. Vérifier zéro `missing_item`, puis 0121 → 0106 et 6001 → 6002. Tester la reconnexion en cours de recherche.
2. Sur île neuve, atteindre le premier autocraft 4k. Vérifier la première plaque d'acier, la consommation du tamis et le broyage. Essayer les cinq anciennes recettes avant et après correction.
3. Atteindre la salle blanche sans substrat T5, puis fabriquer le premier circuit quantique, la première pastille et le premier contrôleur OmniSequence. Vérifier les huit substitutions et les voies créatives Botania.
4. Partir et revenir de la Lune sans pétrole importé. Obtenir les trois premiers échantillons Cataclysm, puis la première table Sculk, sans objets administrateur.
5. Contrôler les recettes dynamiques des singularités. Produire un lingot d'infini, tester la duplication sous les trois formes, former l'Inverseur avec le hub survie et terminer 0C08 puis 0C09.
