# Entropic Research (Mod — Minecraft 1.21.1 · NeoForge)

Mod cœur du modpack **Beyond Entropy** (`modid`: `entropic_research`, package: `com.beyondentropy.entropicresearch`).

## Commandes courantes

```bash
cd mod
./gradlew runData     # Régénère tags c:, loot tables, recettes, advancements, blockstates, modèles et EN/FR
./gradlew build       # Compile et génère build/libs/entropic_research-*.jar
./gradlew runClient   # Lance un client Minecraft 1.21.1 avec le mod
./gradlew runServer   # Lance un serveur dédié 1.21.1 (--nogui)
./gradlew runGameTestServer # Exécute les GameTests (diagnostic des multiblocs)
```

## Architecture

- `EntropicResearch.java` & `ERConfig.java` — point d'entrée `@Mod("entropic_research")` et config serveur.
- `skyblock/` — générateur Skyblock vide (`SkyblockChunkGenerator`), île sculptée (`SkyblockIslandBuilder`), événements de spawn/filet anti-chute (`SkyblockEvents`) et **Tamis entropique** (`EntropicSieve*`).
- `material/` — registre déclaratif des matériaux (`ERMaterials`, `MaterialEntry`, `MaterialForm`) : Étain, Bronze, Fonte, Acier, Silicium, Titane, Alliage supraconducteur et compléments Cuivre/Fer/Or.
- `fluid/` — 13 fluides (`ERFluids`) : vapeur, solvant, résine photorésist, lubrifiant, hydrocarbures craqués, acide de gravure, caloporteur purifié, azote liquide et gazeux, hélium liquide, biomasse arcanique, plasma de quarks, fluide temporel.
- `machine/` — socle mono-bloc (`AbstractMachine*`, `MachineEnergyStorage`, `SidedItemHandler`, `upgrade/`) + Générateur, Broyeur, Presse mécanique, Laveur à fluides, Chaudière & Turbine vapeur, Pompe à eau, Assembleur de circuits, Réacteur chimique et Séquenceur ADN.
- `multiblock/` — framework orientable (`MultiblockPattern`, `MultiblockBlueprints`, `StructuralTier` : 6 grades), ports Item/Fluide/Énergie (`port/`), pose en un clic par le *Constructeur de multiblocks* (`item/MultiblockBuilderItem`) et **15 multiblocks** (largeur × hauteur × profondeur) :
  - 3×3×3 Haut-Fourneau (`blastfurnace/`) · 5×9×5 Tour de distillation (`distillation/`)
  - 9×4×7 Salle blanche (`cleanroom/`) · 7×7×11 Photolithographie (`photolithography/`)
  - 11×7×7 Pétrochimie (`petrochemical/`) · 11×9×11 Convergence (`convergence/`) · 13×7×9 Cryogénie (`cryogenic/`) · 11×13×11 Plasma (`plasma/`) · 13×9×13 Bioréacteur (`bioreactor/`)
  - 19×23×19 Forge exotique (`exoticforge/`) · 31×7×31 Accélérateur (`accelerator/`) · 21×27×33 Fusion draconique (`fusion/`) · 31×19×31 Assembleur transfini (`extreme/`)
  - 31×37×31 Stabilisateur quantique (`quantumstabilizer/`) · 65×49×65 Inverseur d'Entropie (`entropy/`)
- `research/` — **Banc de recherche** (`ResearchBench*`), arbre `ERResearches`, persistance `ResearchSavedData` et resynchronisation multijoueur `ResearchEvents`.
- `compat/` — intégrations natives **EMI** (`compat/emi/`, catégories + previews 3D multiblocks), **Jade** (`compat/jade/`) et pont Mixin Botania/Productive Bees.
- `datagen/` — providers complets (tags, loot, recettes, advancements, blockstates, modèles, EN/FR).
