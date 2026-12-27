<p align="center">
  <img src="pack/icon.png" alt="Beyond Entropy" width="220" />
</p>

# Beyond Entropy

Modpack **Skyblock expert technomagique** pour **Minecraft 1.21.1 (NeoForge)**, articulé autour du mod maison **Entropic Research** (`entropic_research`).

De l'île Skyblock initiale jusqu'au **Monument Inverseur d'Entropie 13×13×13**, la progression **T0 → T12** relie industrie, microélectronique en salle blanche, pétrochimie, magie (**Botania** & **Ars Nouveau**), bio-génétique (**Productive Bees** & **Hostile Neural Networks**), nucléaire (**Mekanism**), conquête spatiale (**Ad Astra**), **Draconic Evolution**, **Avaritia** et **OmniSequence: Transfinite** — sans Create ni GregTech.

## Points clés

- **Mod cœur `Entropic Research`** : générateur Skyblock + île sculptée, Tamis entropique, machines (Broyeur, Presse, Laveur, Chaudière/Turbine vapeur, Pompe à eau autonome, Assembleur de circuits, Réacteur chimique, Séquenceur ADN, Banc de recherche), **15 multiblocks orientables évolutifs** (Haut-Fourneau 3×3×3, Tour de distillation 3×5×3, Complexe pétrochimique 5×5×5, Salle blanche 5×4×5, Unité de photolithographie 5×4×5, Chambre de convergence 5×5×5, Centrale cryogénique 5×5×5, Synthétiseur à plasma 5×5×5, Bioréacteur technomagique 5×5×5, Accélérateur de particules synchrotron 13×5×13, Forge de matière exotique 5×5×5, Chambre de fusion draconique 9×9×9, Assembleur transfini 5×5×5, Stabilisateur quantique 11×9×11, Inverseur d'Entropie 13×13×13), système de **6 grades structurels** (`T1 → T11`) améliorables sur place, Constructeur de multiblocks, upgrades universels, intégrations **EMI** et **Jade** natives.
- **Livre de quêtes bilingue EN / FR** : **598 quêtes** dans **22 chapitres** FTB Quests (T0 → T12 + 8 branches de mods).
- **13 scripts KubeJS expert** : unification des métaux (`#c:`), boucles de ressources Skyblock, refonte technomagique inter-mods et post-game créatif verrouillé derrière T12.

## Structure du monorepo

```text
beyond-entropy/
├── Modpack-TODO.md       # Feuille de route et document de conception
├── docs/                 # Conventions et audit de progression T0–T12
├── mod/                  # Mod maison : Entropic Research (NeoForge 1.21.1 / Java 21)
├── rustopt/              # Mod d'optimisation natif Rust SIMD + Rayon (Beyond Entropy Edition)
└── pack/                 # Modpack : KubeJS, configs, FTB Quests EN/FR, manifeste et scripts
```

## Stack technique

- **Minecraft** : `1.21.1`
- **Mod Loader** : **NeoForge `21.1.268`**
- **Java** : **JDK 21**
- **Mod cœur** : **Entropic Research** (`modid` : `entropic_research`)
- **Quêtes, UI & scripts** : **FTB Quests**, **KubeJS**, **EMI**, **Jade**

## Démarrage rapide

### 1. Compiler les mods maison (JDK 21 + Rust `cargo` requis pour RustOpt)

```bash
cd mod
./gradlew build

cd ../rustopt
./gradlew build
```

*(Autres tâches utiles : `./gradlew runData`, `./gradlew runClient`, `./gradlew runServer`.)*

### 2. Installer et synchroniser dans PrismLauncher

1. Créer une instance **Minecraft `1.21.1`** + **NeoForge `21.1.268`** (Java 21, 6–8 Go RAM conseillés).
2. Télécharger les mods Modrinth + synchroniser le pack :
   ```bash
   ./pack/scripts/download-mods.py "/chemin/vers/PrismLauncher/instances/Beyond Entropy/minecraft"
   ```
   Puis installer les quelques mods CurseForge-only listés en fin d'exécution depuis PrismLauncher.
3. Après toute modification du mod ou du pack :
   ```bash
   ./pack/scripts/sync-mod.sh "/chemin/vers/PrismLauncher/instances/Beyond Entropy"
   ```

### 3. Valider le pack (quêtes, KubeJS, manifeste)

```bash
python3 pack/scripts/validate-pack.py
```

## Conventions & Documentation

- [docs/conventions.md](docs/conventions.md) — nomenclature des identifiants, tickets et branches Git
- [mod/README.md](mod/README.md) — architecture du mod *Entropic Research*
- [pack/README.md](pack/README.md) — détails d'installation et langues du modpack
- [docs/audit-progression/README.md](docs/audit-progression/README.md) — audit de progression T0–T12
