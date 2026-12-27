<p align="center">
  <img src="pack/icon.png" alt="Beyond Entropy" width="220" />
</p>

# Beyond Entropy

An **expert technomagic Skyblock** modpack for **Minecraft 1.21.1 (NeoForge)**, built around the custom core mod **Entropic Research** (`entropic_research`).

From your starting Skyblock island all the way to the **13×13×13 Entropy Reverser Monument**, the **T0 → T12** progression weaves together industry, cleanroom microelectronics, petrochemistry, magic (**Botania** & **Ars Nouveau**), bio-genetics (**Productive Bees** & **Hostile Neural Networks**), nuclear physics (**Mekanism**), space exploration (**Ad Astra**), **Draconic Evolution**, **Avaritia**, and **OmniSequence: Transfinite** — without Create or GregTech.

## Highlights

- **Core Mod `Entropic Research`**: Custom Skyblock world generator + sculpted starting island, Entropic Sieve, upgradable Botany Pots farmlands (`T1 → T9`), single-block machines (Crusher, Mechanical Press, Fluid Washer, Steam Boiler & Turbine, Autonomous Water Pump, Circuit Assembler, Chemical Reactor, DNA Sequencer, Research Bench), **15 rotatable, upgradeable multiblocks** (3×3×3 Blast Furnace, 3×5×3 Distillation Tower, 5×5×5 Petrochemical Complex, 5×4×5 Cleanroom, 5×4×5 Photolithography Unit, 5×5×5 Convergence Chamber, 5×5×5 Cryogenic Plant, 5×5×5 Plasma Synthesizer, 5×5×5 Technomagic Bioreactor, 13×5×13 Synchrotron Particle Accelerator, 5×5×5 Exotic Matter Forge, 9×9×9 Draconic Fusion Chamber, 5×5×5 Transfinite Assembler, 11×9×11 Quantum Stabilizer, 13×13×13 Entropy Reverser), **6 structural casing tiers** (`T1 → T11`) upgradeable in place, Multiblock Constructor, universal machine upgrades, Redstone & Electric Heater Ports, and native **EMI** + **Jade** integrations.
- **Native Rust Optimization (`RustOpt`)**: Cross-platform JNI + SIMD + Rayon accelerator (off-heap entity physics, client frustum/crowd culling, directional chunk loading, AI throttling, item/XP merging, and AE2 storage diffs).
- **Bilingual EN / FR Quest Book**: **598 quests** across **22 FTB Quests chapters** (T0 → T12 main campaign + 8 mod branches).
- **13 Expert KubeJS Scripts**: Full metal unification (`#c:`), Skyblock resource loops, cross-mod technomagic recipes, and creative post-game locked behind T12.

## Monorepo Layout

```text
beyond-entropy/
├── Modpack-TODO.md       # Roadmap and design document
├── docs/                 # Conventions and T0–T12 progression audit
├── mod/                  # Core mod: Entropic Research (NeoForge 1.21.1 / Java 21)
├── rustopt/              # Native Rust SIMD + Rayon performance mod (Beyond Entropy Edition)
└── pack/                 # Modpack: KubeJS, configs, EN/FR FTB Quests, manifests, and scripts
```

## Tech Stack

- **Minecraft**: `1.21.1`
- **Mod Loader**: **NeoForge `21.1.268`**
- **Java**: **JDK 21**
- **Core Mod**: **Entropic Research** (`modid`: `entropic_research`)
- **Quests, UI & Scripting**: **FTB Quests**, **KubeJS**, **EMI**, **Jade**

## Quick Start

### 1. Build the Custom Mods (JDK 21 + Rust `cargo` required for RustOpt)

```bash
cd mod
./gradlew build

cd ../rustopt
./gradlew build
```

*(Other useful tasks: `./gradlew runData`, `./gradlew runGameTestServer`, `./gradlew runClient`, `./gradlew runServer`.)*

### 2. Install and Sync into PrismLauncher

1. Create a **Minecraft `1.21.1`** + **NeoForge `21.1.268`** instance (Java 21, 6–8 GB RAM recommended).
2. Download Modrinth mods and sync the pack:
   ```bash
   ./pack/scripts/download-mods.py "/path/to/PrismLauncher/instances/Beyond Entropy/minecraft"
   ```
   Then install the few CurseForge-only mods listed at the end of the output via PrismLauncher.
3. After any change to the mod or pack:
   ```bash
   ./pack/scripts/sync-mod.sh "/path/to/PrismLauncher/instances/Beyond Entropy"
   ```

### 3. Validate & Export the Pack

```bash
python3 pack/scripts/validate-pack.py
python3 pack/scripts/export-pack.py --use-lock
```

## Conventions & Documentation

- [docs/conventions.md](docs/conventions.md) — ID naming, tickets, and Git branch conventions
- [mod/README.md](mod/README.md) — *Entropic Research* mod architecture
- [pack/README.md](pack/README.md) — Modpack installation details and languages
- [docs/audit-progression/README.md](docs/audit-progression/README.md) — T0–T12 progression audit
