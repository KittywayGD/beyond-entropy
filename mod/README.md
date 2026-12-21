# Entropic Research (Mod — Minecraft 1.21.1 · NeoForge)

Mod cœur du modpack **Beyond Entropy** (`modid`: `entropic_research`, package: `com.beyondentropy.entropicresearch`).

## Commandes courantes

```bash
cd mod
./gradlew runData     # Régénère tags c:, loot tables, recettes, advancements, blockstates, modèles et EN/FR
./gradlew build       # Compile et génère build/libs/entropic_research-*.jar
./gradlew runClient   # Lance un client Minecraft 1.21.1 avec le mod
./gradlew runServer   # Lance un serveur dédié 1.21.1 (--nogui)
```

## Architecture

- `EntropicResearch.java` & `ERConfig.java` — point d'entrée `@Mod("entropic_research")` et config serveur.
- `skyblock/` — générateur Skyblock vide (`SkyblockChunkGenerator`), île sculptée (`SkyblockIslandBuilder`), événements de spawn/filet anti-chute (`SkyblockEvents`) et **Tamis entropique** (`EntropicSieve*`).
- `material/` — registre déclaratif des matériaux (`ERMaterials`, `MaterialEntry`, `MaterialForm`) : Étain, Bronze, Fonte, Acier, Silicium et compléments industriels Cuivre/Fer/Or.
- `fluid/` — Vapeur, Solvant chimique, Résine photorésist et Huile lubrifiante (`ERFluids`).
- `machine/` — socle mono-bloc (`AbstractMachine*`, `MachineEnergyStorage`, `SidedItemHandler`, `upgrade/` Vitesse/Efficacité/Parallèle Mk.I–IV) + Générateur solide, Broyeur, Presse mécanique, Laveur à fluides, Chaudière & Turbine vapeur, Assembleur de circuits, Réacteur chimique et Séquenceur ADN.
- `multiblock/` — framework orientable (`MultiblockPattern`, `MultiblockBlueprints`, `MultiblockBuilderItem`), ports universels Item/Fluide/Énergie (`port/`) et **6 multiblocks** :
  - Haut-Fourneau 3×3×3 (`blastfurnace/`)
  - Tour de distillation 3×5×3 (`distillation/`)
  - Salle blanche 5×4×5 (`cleanroom/`)
  - Chambre de convergence arcanique 5×5×5 (`convergence/`)
  - Synthétiseur à plasma 5×5×5 (`plasma/`)
  - Inverseur d'Entropie 7×7×7 (`entropy/`)
- `research/` — **Banc de recherche** (`ResearchBench*`), arbre `ERResearches`, persistance `ResearchSavedData` et resynchronisation multijoueur `ResearchEvents`.
- `compat/` — intégrations natives **EMI** (`compat/emi/`, catégories + previews 3D multiblocks), **Jade** (`compat/jade/`) et pont Mixin Botania/Productive Bees.
- `datagen/` — providers complets (tags, loot, recettes, advancements, blockstates, modèles, EN/FR).
