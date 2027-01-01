# Audit de Beyond Entropy 0.4.3

**Décision recommandée — suspendre la publication.** Le contrôle utilisé par la CI échoue. L’export hors ligne produit trois archives lisibles, mais les instructions du serveur et du client Modrinth ne suffisent pas à reconstituer le pack CurseForge. Le problème le plus important pour une partie en cours est que l’installation choisie peut changer une recette de fin de jeu.

Révision du pack `0dd7998` · Minecraft 1.21.1 · NeoForge 21.1.268. Le dossier `pack/` est resté inchangé pendant l’audit. Les sources du mod cœur évoluaient en parallèle. Le JAR local ne constitue donc pas une preuve d’identité avec la publication CurseForge.

[707 quêtes et prérequis](quetes.csv) · [293 recettes ajoutées en simulation](recettes.csv) · [96 projets tiers comparés](distribution.csv) · [Vérification reproductible](verifier.py)

Les identifiants FTB sont des chaînes de 16 caractères. À l’import CSV, choisir le format texte pour préserver les derniers chiffres. Les colonnes d’impact portent sur les cinq absences du manifeste dans le verrou Modrinth, en supposant les bibliothèques nécessaires au démarrage déjà rétablies.

## 1. Ce qui bloque la livraison

### P0 — La CI s’arrête sur deux recettes T5

**Reproduit** avec `python pack/scripts/validate-pack.py`. L’assertion [ligne 957](../../pack/scripts/validate-pack.py#L957) signale `beyond_entropy:ars_auto/magebloom_crop_convergence` et `beyond_entropy:ars_auto/gaia_ingot_convergence`. Cette commande précède les exports dans [la CI](../../.github/workflows/ci.yml#L111), [l’export](../../.github/workflows/export-modpack.yml#L200) et [la publication](../../.github/workflows/publish-curseforge.yml#L215).

Les [deux recettes](../../pack/kubejs/server_scripts/06_t5_arcana_convergence.js#L245) demandent respectivement 500 et 5 000 mB de `entropic_research:liquid_source`. Le validateur modélise la vapeur produite hors recette, mais ignore [la conversion de Source Ars en fluide](../../mod/src/main/java/com/beyondentropy/entropicresearch/compat/MagicFluidBridge.java#L181). Le JAR Ars Nouveau 5.14.0 contrôlé correspond au SHA-512 Modrinth. L’inspection Java confirme la présence du champ SOURCE_CAPABILITY et des méthodes de lecture, réception et extraction attendues.

**Expérience isolée.** En ajoutant uniquement ce fluide à l’ensemble initial du calcul, en mémoire, 545 recettes sur 549 et les 189 objets Entropic Research des quêtes deviennent accessibles. Les quatre exceptions restantes sont prévues pour les minerais en Skyblock. Cela isole une lacune du modèle. La possibilité de transférer réellement la Source dans la Chambre reste à valider en jeu.

**Correction proposée.** Ajouter une voie conditionnelle qui dépend d’Ars Nouveau, d’un stockage extractible et d’un moyen de transfert. Vérifier les deux crafts sur le pack et le cas négatif sans Source. Ne pas supprimer l’assertion ni considérer le fluide disponible dès la première seconde.

### P0 — Des dépendances obligatoires manquent au client Modrinth et au serveur

**Reproduit** sur les archives générées avec `--use-lock`, sans répertoire de JAR complémentaires. Les cinq bibliothèques ci-dessous n’apparaissent ni dans les téléchargements automatiques, ni dans les 14 compléments manuels, ni dans les JAR déposés directement. Les dépendances sont déclarées dans les métadonnées NeoForge des JAR examinés.

| Bibliothèque absente | Version du verrou CurseForge | Exemple de consommateur |
|---|---|---|
| Architectury API | 13.0.12 | FTB Quests, FTB Chunks et Squat Grow |
| FTB Library | 2101.1.41 | FTB Quests, FTB Ultimine |
| FTB Teams | 2101.1.12 | FTB Quests, FTB Chunks |
| Curios | 9.6.1 | Ars Nouveau |
| Patchouli | 1.21.1-93 | Botania Revived |

Le lanceur peut éventuellement installer certaines dépendances lors d’un ajout manuel. Le script serveur ne le fait pas. [L’exporteur](../../pack/scripts/export-pack.py#L196) connaît déjà ces projets pour CurseForge. [L’installateur serveur](../../pack/scripts/export-pack.py#L326) ne traite que les téléchargements Modrinth puis imprime une liste.

**Correction proposée.** Calculer les dépendances requises pour chaque plateforme et chaque côté, y compris les ajouts manuels. Vérifier leur présence dans un dossier vide avant d’autoriser le lancement. Un fichier distribué manuellement doit avoir une version cible précise. Valider ensuite une connexion client-serveur.

### P1 — Le verrou Modrinth omet cinq mods du manifeste et change le T11

Le verrou du 26 décembre ne contient ni Mega Cells, ni Mekanism Extras, ni Applied Botanical Machinery, ni Ars Énergistique, ni LibX. Ces cinq projets sont déclarés essentiels dans [modlist.json](../../pack/manifest/modlist.json) et présents dans [cflock.json](../../pack/manifest/cflock.json). [Le mode hors ligne](../../pack/scripts/export-pack.py#L501) accepte le fichier existant sans le rapprocher du manifeste. Le champ `unresolved` vide est donc insuffisant. Les différences de noms connues entre plateformes ont été normalisées avant comparaison.

| Branche | Quêtes dont les tâches citent un mod absent | Autres quêtes dépendantes |
|---|---:|---:|
| AE2 | 1 | 1 |
| Ars Nouveau | 2 | 2 |
| Botania | 6 | 0 |
| Mekanism | 4 | 0 |
| **Total** | **13** | **3** |

Les quatre quêtes Mekanism 5023 à 5026 ne portent pas le drapeau optionnel. Aucune des 16 quêtes concernées ne figure dans les 182 quêtes du graphe menant au Cœur, objectif inclus. Le graphe des recettes, lui, change aussi sur le parcours principal.

**Simulation Node.** Tous les mods déclarés présents donnent 293 ajouts. En retirant les cinq identifiants, il en reste 280. Trois recettes Mega Cells et dix Mekanism Extras disparaissent. Une autre recette conserve son identifiant mais change de composition. La [Grande Convergence](../../pack/kubejs/server_scripts/11_expert_t6_t12_endgame.js#L940) remplace le circuit infini par une pastille d’antimatière à chaque emplacement Z. La grille comporte deux Z. L’absence de Mekanism Extras enlève donc une étape T10 au Catalyseur d’infini.

**Correction proposée.** Régénérer les deux verrous ensemble, puis refuser l’export si un mod essentiel manque ou si une recette critique change entre profils. Vérifier les fichiers réellement résolus par le workflow distant, qui emploie `--lock`. Le résultat hors ligne ne préjuge pas de cette résolution en ligne.

## 2. Progression et équilibrage

### P1 — Le bac créatif Mekanism échappe au verrou du Cœur

**Constat sur les données.** Dans le JAR Re:Avaritia 1.4.6.r3 vérifié par SHA-512, le fichier `data/avaritia/recipe/mek_creative_bin.json` produit `mekanism:creative_bin` sur table de niveau 4. Ses conditions exigent Mekanism et Mekanism Generators, tous deux sélectionnés. Il utilise notamment des lingots et un catalyseur d’infini, des bacs ultimes et des cadres de réacteur. Il ne demande ni Cœur ni cristal d’entropie nulle.

La [liste des recettes créatives](../../pack/kubejs/server_scripts/11_expert_t6_t12_endgame.js#L1133) traite le cube d’énergie et deux réservoirs Mekanism, mais omet ce bac. Aucune suppression de sa recette ou de sa sortie n’a été observée dans la simulation. Il est également absent de la liste d’exclusion OmniSequence. L’effet réel d’un bac vide et la possibilité de le dupliquer n’ont pas été établis.

**Correction proposée.** Si toutes les récompenses créatives doivent attendre le T12, retirer l’ancienne recette, appliquer le même coût que pour les autres objets créatifs, puis tester le remplissage et l’extraction. Vérifier la liste finale des recettes après chargement de toutes les intégrations.

### Contrôles par étape

| Étape | Ce qui a été vérifié | Test restant |
|---|---|---|
| T0–T1 | L’île place déjà un tamis et un banc. Le marteau est dans le coffre. Le tamis manuel fonctionne sans FE dans le code. L’automatisation du gravier demande 20 FE/t. | Refaire le démarrage sans récompenses ni commandes, puis la première production d’acier. |
| T2–T4 | La boucle Skyblock fournit notamment quartz, Certus, poudre de Blaze et débris antiques. Les deux recettes AE2 alternatives examinées convertissent une forme câble en bloc. | Vérifier les premières presses AE2, la production de polymère et la salle blanche avec les tags réels. |
| T5–T6 | Les deux recettes Source expliquent tout l’échec du modèle. La branche Mekanism Extras ajoute une recette de naquadah brut en monde vide. | Tester un bocal Ars, un port fluide et une première production de naquadah. |
| T7–T9 | Le contrôleur OmniSequence impose l’antimatière quand Mekanism est chargé. Les listes d’exclusion sont synchronisées. | Tester les voies de duplication, l’accès orbital et la première fusion draconique. |
| T10–T11 | Le circuit infini demande une matrice T10 et l’alliage Spectrum. La variante sans Mekanism Extras modifie le Catalyseur d’infini. | Comparer les grilles obtenues par les trois distributions et vérifier les apports de chaque mod tiers. |
| T12 | Le Cœur exige deux cristaux, deux archives, quatre lingots d’infini, deux Chronos et 8 000 mB de résine. Le coût nominal est de 2 097 152 FE/t pendant 800 ticks, soit 1 677 721 600 FE hors modificateurs. | Exécuter un cycle complet dans l’Inverseur 65 × 49 × 65, avec redémarrage et validation de la quête. |

Sources principales du parcours [île](../../mod/src/main/java/com/beyondentropy/entropicresearch/skyblock/SkyblockIslandBuilder.java#L150), [tamis](../../mod/src/main/java/com/beyondentropy/entropicresearch/skyblock/EntropicSieveBlockEntity.java#L138), [ressources Skyblock](../../pack/kubejs/server_scripts/07_skyblock_loop.js), [OmniSequence](../../pack/kubejs/server_scripts/04_t7_omnisequence_gate.js) et [Cœur](../../pack/kubejs/server_scripts/09_t7_to_t12_endgame.js#L246).

## 3. Fiabilité des exports et de la validation

| Contrôle | Résultat et interprétation |
|---|---|
| Export verrouillé | CurseForge contient 98 références dont deux projets maison. Modrinth propose 72 téléchargements et le serveur 61, avec deux JAR maison et 14 compléments manuels chacun. |
| Intégrité | Les trois archives passent la lecture CRC, sans chemin dupliqué. Les 60 fichiers de configuration et KubeJS sont identiques aux sources dans chaque archive. Le script Python serveur compile. Les six natifs RustOpt sont présents, sans exécution sur les six systèmes. |
| Quêtes | 707 quêtes, 23 chapitres, 816 relations, aucun cycle signalé. Les 27 références d’avancements Entropic Research ont un fichier généré. Les 707 titres français ont été extraits. |
| Langues et configuration | Contrôles FTB FR/EN réussis. Mêmes 76 clés KubeJS dans chaque langue. Huit TOML analysés. Les trois copies de defaultconfigs sont identiques à celles de config. Le contrôle OmniSequence compte 87 objets protégés. |
| Scripts | 13 scripts serveur, un client et un de démarrage. La vérification textuelle trouve 236 identifiants littéraux. L’exécution simulée des boucles en produit 293 distincts. Les 134 grilles extraites ont des lignes de largeur égale et des symboles conformes aux clés. |
| Instance locale | L’instance CurseForge disponible contient Entropic Research 0.4.2. Sur 72 fichiers du verrou Modrinth, 61 portent le même nom localement, 57 ont le même SHA-512. Les quatre différences concernent KubeJS, Rhino, Construction Sticks et Sophisticated Storage. Un écart entre plateformes ne prouve pas une corruption. |

### P1 — L’installation peut continuer avec un pack incomplet

Le [lanceur Windows](../../pack/scripts/export-pack.py#L300) appelle le serveur après la commande de téléchargement même si Python échoue. Sur [Linux/macOS](../../pack/scripts/export-pack.py#L272), la condition à gauche de `&&` peut également échouer sans arrêter le script. Un téléchargement Modrinth réussi suffit à poser `.mods-installed`, même si les ajouts manuels manquent. Ce marqueur ne dépend pas de la version et peut survivre à une mise à jour.

Faire échouer explicitement chaque lanceur si l’installation échoue, vérifier les compléments avant le lancement et lier le marqueur au contenu du manifeste. Dans le fichier Modrinth, KubeJS et Rhino sont marqués facultatifs côté client et serveur. Les rendre obligatoires pour ce pack afin de préserver les scripts et l’objet créé au démarrage.

### P2 — Le contrôle de progression surestime sa couverture

[Le modèle](../../pack/scripts/validate-pack.py#L865) considère tous les objets externes et les tags inconnus disponibles. Son environnement JavaScript simule aussi la présence de tous les mods et objets. Il ne prouve donc pas qu’une partie est terminable depuis l’île. L’ancien [audit de progression](../audit-progression/README.md) porte sur la 0.2.0. Les chiffres 598 quêtes et 22 chapitres du README racine ne correspondent plus aux données.

Faire valider les recettes dynamiques pour chaque sélection de mods, puis construire un graphe à partir des registres réellement chargés. Inclure les sources hors recettes, les machines, les tags, les fluides et les dimensions accessibles. Conserver un test explicite pour les objets créatifs T12 et un autre pour les tâches des branches facultatives.

## 4. Reproduction et limites

Depuis la racine, avec Python 3.11 ou supérieur et Node.js disponibles, lancer les deux commandes séparément. La première doit reproduire l’échec T5 sur la révision examinée. La seconde régénère les trois CSV et effectue une simulation distincte, sans réécrire le validateur.

```powershell
python pack/scripts/validate-pack.py
python docs/audit-modpack/verifier.py
```

Pour l’export, utiliser un JAR local Entropic Research et un JAR RustOpt universel. Le contrôle a utilisé la copie RustOpt 1.0.0 de l’instance locale en lecture seule. La commande suivante emploie les chemins de build par défaut.

```powershell
python pack/scripts/export-pack.py --use-lock --cf-strict --require-universal --output-dir dist/audit-0dd7998
```

Les archives de contrôle sont des sorties locales de diagnostic. Aucun téléchargement, envoi ou changement dans l’instance de jeu. Aucun démarrage complet du serveur ou client 0.4.3, aucun test de performances, de migration de sauvegarde ou de partie T0–T12. L’audit porte sur les fichiers, les métadonnées disponibles, les simulations et les sorties d’export. La priorité après correction est un démarrage à blanc sur un serveur dédié puis une connexion avec chaque client.

