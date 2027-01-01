# Audit d’Entropic Research 0.4.3

Révision `0dd7998` · Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · Windows

**Avis de livraison.** Désactiver provisoirement le calcul accéléré AE2 et corriger la facturation des machines avant diffusion. Pour un serveur multijoueur, vérifier aussi les actions du constructeur sur les zones protégées. Aucun réglage ni fichier de production n’a été changé par cet audit.

Le périmètre couvre le mod cœur [mod/](../../mod/). Les chemins Java ci-dessous partent de [la racine du package](../../mod/src/main/java/com/beyondentropy/entropicresearch/). Revue ciblée des chemins critiques parmi 284 fichiers Java, compilation complète, serveur de test et contrôle du JAR. Le pack KubeJS, la progression complète, RustOpt, le rendu client et le profilage en charge restent hors périmètre. Les tests de compatibilité en conditions réelles restent à faire, notamment avec AE2 19.2.20 référencé par le pack.

## Résultats mesurés

| Contrôle | Résultat |
|---|---|
| `gradlew.bat --offline build runGameTestServer --rerun-tasks` depuis mod/ | Succès en 15 s après retrait de la sonde. Avertissement sur des API dépréciées. |
| Serveur NeoForge | 47/47 tests obligatoires réussis. La tâche Gradle `test` indique `NO-SOURCE`. Les GameTests sont exécutés séparément en CI. |
| Ressources livrées | 1 151 JSON lus avec Gson, dont 328 recettes du mod. Aucune texture locale directement référencée dans le dictionnaire textures des modèles ne manque au JAR. |
| Traductions | 701 clés par langue, mêmes clés EN et FR. Aucun écart détecté de nombre de paramètres usuels ni de clé littérale du mod dans les appels directs à translatable. |
| Couverture utile | Formation et orientation des structures, migrations NBT, sorties automatiques, fluides, lots parallèles de multiblocs, aller-retour du paquet réseau et graphes AE2 synthétiques. |

Ces contrôles ne valident ni la disponibilité de chaque ingrédient dans le pack ni le chargement des mixins tiers. Le profil Gradle inclut EMI et Jade, sans AE2. La réussite des tests de graphe ne prouve donc pas qu’un réseau ME réel exécute le même plan.

## Priorité haute

### 1. Le solveur valide un plan impossible à lancer — reproduit en Java

[CraftingDagSolver.java, lignes 282–313](../../mod/src/main/java/com/beyondentropy/entropicresearch/compat/ae2/CraftingDagSolver.java#L282) et 384–461. Pour obtenir R, il faut A et B. Fabriquer A consomme X et restitue Y. Fabriquer B consomme Y et restitue X. Le stock de départ est vide. Aucun des deux crafts ne peut commencer.

La [sonde](Probe.java) obtient pourtant `simulation=false`, cinq stocks utilisés à zéro et `crafts=[1, 1, 1]`. La vérification des descendants ne voit pas la dépendance entre branches sœurs. Le calcul crédite les retours avant d’avoir établi que les entrées sont disponibles. Le risque en jeu est un travail en attente indéfinie si le pont AE2 transmet un tel graphe.

**Correction.** En attendant une vérification d’ordre d’exécution, déléguer à AE2 les graphes qui réutilisent des retours entre branches. Tester le cas sans stock, puis avec un X initial permettant le démarrage. Contrôler aussi les sorties secondaires.

**Mesure immédiate proposée.** Dans la configuration serveur du mod, section `[ae2_optimization]`, régler `enableFastAe2Crafting = false`. Cette option vaut true par défaut (ERConfig.java, 71–74). AE2FastCraftingHelper.java, 85–87, renvoie alors null et laisse AE2 calculer son plan. Les autres mixins restent actifs.

### 2. Le broyeur facture deux opérations pour une seule sortie — reproduit sur serveur

[AbstractMachineBlockEntity.java, lignes 243–285 et 306–325](../../mod/src/main/java/com/beyondentropy/entropicresearch/machine/AbstractMachineBlockEntity.java#L243). Le calcul du lot vérifie la place pour une exécution puis détermine sa taille d’après les entrées. L’énergie est débitée pour tout le lot. La boucle finale vérifie la place après chaque opération et s’arrête quand elle manque.

Broyeur parallèle T1, 63 graviers et 64 terres en sortie, 40 ticks sans extraction externe.

| Pierres en entrée | Pierres restantes | Graviers finaux | FE consommés |
|---:|---:|---:|---:|
| 1 | 0 | 64 | 800 |
| 2 | 1 | 64 | 1 600 |

La perte mesurée est de 800 FE. Aucun objet perdu dans ce test. Simuler les entrées et les sorties cumulées sur une copie de l’inventaire avant le premier débit. Tester aussi le cas où deux places sont libres, les sorties multiples et les sous-produits aléatoires.

### 3. Le constructeur comptabilise des modifications sans vérifier leur réussite — revue de code

[MultiblockBuilderItem.java](../../mod/src/main/java/com/beyondentropy/entropicresearch/item/MultiblockBuilderItem.java#L251), lignes 251–269, 307–316, 485–498 et 618–651. La pose débite avant le changement de bloc. Le démontage ajoute le bloc à restituer après l’appel. L’amélioration rend l’ancien composant. Ces trois chemins ignorent le booléen de `setBlock`. Le démontage vide aussi certains inventaires avant confirmation. En cas d’échec, le bilan peut diverger de l’état du monde. Aucune duplication reproduite.

Le code ne vérifie pas explicitement les droits du joueur pour chaque position distante. La boucle d’amélioration lit également les blocs sans le contrôle de chunk chargé utilisé à la pose. L’effet dépend des protections installées.

**Correction.** Vérifier les droits et la disponibilité de chaque position avant débit, gérer les refus et rembourser la source initiale en cas d’échec. Ne restituer un bloc qu’après confirmation. Tester en survie avec deux joueurs, une frontière de zone, un chunk absent et un refus de modification. Vérifier la conservation des objets entre monde, inventaire et réseau ME.

## Priorité moyenne

### 4. CRAFT_LESS peut proposer trois unités quand six sont réalisables — reproduit en Java

[CraftingDagSolver.java, lignes 156–179](../../mod/src/main/java/com/beyondentropy/entropicresearch/compat/ae2/CraftingDagSolver.java#L156). Avec six X en stock, un lot consomme trois X, produit quatre A et restitue trois B. Chaque R nécessite un A et un B. Le solveur accepte directement six R. Pour une demande de huit, il propose trois R. À quatre R, il ne programme qu’un lot et manque d’un B. À cinq ou six, il programme deux lots et réussit.

La recherche binaire suppose que tous les montants inférieurs à un montant réalisable réussissent aussi. Ici, les arrondis par lot invalident cette hypothèse. Désactiver cette recherche lorsque des retours ou sous-produits alimentent le graphe, ou prouver la monotonie avant de l’utiliser. Comparer les résultats à une énumération exhaustive sur de petits graphes.

### 6. Deux bancs peuvent débiter la même recherche — revue de code

[ResearchBenchBlockEntity.java, lignes 119–164 et 196–203](../../mod/src/main/java/com/beyondentropy/entropicresearch/research/ResearchBenchBlockEntity.java#L119), ResearchSavedData.java, 83–93. Le verrou de recherche est local au banc. Deux bancs peuvent accepter le même couple joueur/recherche avant la première fin. Les deux consomment les échantillons, puis un ensemble ne conserve qu’un déblocage. Le retour de markCompleted est ignoré.

Réserver le couple joueur/recherche avant consommation et gérer la libération lors de la destruction du banc. Tester deux bancs, deux joueurs, une déconnexion et un redémarrage. La resynchronisation des recherches déjà terminées existe dans ResearchEvents.java.

## Maintenance

- **Complexité du solveur.** CraftingDagSolver.java, 270–311, parcourt les descendants pour chaque producteur concerné. Sur une chaîne avec retours distincts, le coût cumulé peut être quadratique. Le mode CRAFT_LESS répète aussi l’évaluation. Limiter la promesse de temps linéaire au cas simple et mesurer des chaînes à retours, en plus des graphes en diamant.
- **Documentation.** README.md, lignes 9 et 13, et mod/README.md, ligne 28, annoncent 13 × 13 × 13. Le plan, les traductions et le test de l’Inverseur indiquent 65 × 49 × 65. Corriger les deux guides pour permettre aux joueurs de réserver assez de place.
- **Intégration.** Ajouter un profil de test séparé avec les versions verrouillées du pack. Vérifier le chargement des mixins, la création effective du plan et son exécution sur un réseau ME. Comparer avec l’option rapide désactivée. Garder les 47 tests actuels comme base.

## Reproduire les mesures

Depuis la racine du dépôt avec un JDK 21, après compilation du mod, exécuter la sonde Java directement sur le JAR.

```powershell
java -cp mod/build/libs/entropic_research-0.4.3.jar docs/audit-mod/Probe.java
```

La [sonde du broyeur](AuditBatchGameTest.java) est conservée hors des sources de production. Pour la rejouer, la copier temporairement dans le package gametest du mod, puis exécuter `gradlew.bat runGameTestServer` depuis mod/. Lire les deux lignes `AUDIT inputs=`. Cette sonde journalise les mesures et se termine volontairement avec succès. Les 48 tests de cette exécution incluent cette sonde. La retirer avant de reconstruire le JAR. Pour en faire un test de régression, imposer 800 FE dans les deux cas et vérifier les quantités restantes.

