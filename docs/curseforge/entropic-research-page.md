# CurseForge Listing — Entropic Research

- **Project Name**: `Entropic Research`
- **Summary**: `Core technomagic industry, Skyblock progression, Mekanism-style single-block machines, and 15 animated upgradeable multiblocks (T0–T12) for Beyond Entropy.`
- **Primary Category**: `Technology`
- **Secondary Categories**: `Processing`, `Magic`, `Skyblock`
- **License**: `All Rights Reserved`
- **Source URL**: `https://github.com/KittywayGD/beyond-entropy/tree/main/mod`
- **Issues URL**: `https://github.com/KittywayGD/beyond-entropy/issues`
- **Icon**: `docs/curseforge/icons/entropic-research-icon.png` (512×512)
- **File to Upload**: `entropic_research-0.3.0.jar`
- **Optional Dependencies**: `EMI`, `Jade`

---

## Project Description (copy-paste to CurseForge)

# Entropic Research (NeoForge 1.21.1)

**Entropic Research** is the custom core mod powering the **Beyond Entropy** expert technomagic Skyblock modpack (Minecraft `1.21.1` / NeoForge).

## Key Features

- **Custom Skyblock World Generator & Island** — Dedicated `entropic_research:skyblock` world preset with sculpted starting island, void rescue, `/be_island` commands (`home`, `setspawn`, `regenerate`), and **Entropic Sieve** (manual & automated FE).
- **Single-Block Machines with Mekanism-Style Side Auto-Output** — Mechanical Press, Crusher, Fluid Washer, Steam Boiler, Steam Turbine, Solid Fuel Generator, Autonomous Water Pump, Circuit Assembler, Chemical Reactor, DNA Sequencer, and Research Bench.
  - Built-in collapsible **Auto-Output Side Config** panel on every machine GUI (relative 3×3 face grid showing cardinal direction & adjacent block, master `Auto: ON/OFF` toggle, direct machine-to-machine chaining without pipes, EMI exclusion, and Jade display).
  - Universal Speed, Energy Efficiency, and Parallel (`×2 → ×16`) upgrades + Redstone pause support.
- **15 Rotatable, Upgradeable, Animated Multiblocks (T1 → T12)** — From the 3×3×3 **Blast Furnace** and 3×5×3 **Distillation Tower** to the 5×5×5 **Petrochemical Complex**, **Cleanroom**, **Photolithography Unit**, **Convergence Chamber**, **Cryogenic Plant**, **Plasma Synthesizer**, **Technomagic Bioreactor**, **Exotic Matter Forge**, **Transfinite Assembler**, **9×9×9 Draconic Fusion Chamber**, **11×9×11 Quantum Stabilizer**, **13×5×13 Particle Accelerator**, and the colossal **13×13×13 Entropy Reverser Monument**.
  - 6 structural casing tiers (`T1 → T11`) upgradeable in-place with the **Multiblock Constructor** (with safe disassembly mode).
  - Native 47-state Connected Textures (CTM) on formed casings & glasses, animated boot sequence, real-time 3D renderers (configurable lightweight mode), Redstone & Electric Heater Ports, Fluid Purge buttons, and direct AE2 Pattern Provider integration on controllers.
- **5 Tiers of Upgradable Botany Pots Farmlands (`T1 → T9`)** — `Enriched`, `Catalytic`, `Arcane`, `Bio-Quantum`, and `Entropic` farmlands.
- **Native EMI & Jade Integrations** — Interactive 3D multiblock structure previews in EMI, live multiblock failure diagnostics (*Tier?*, *Catalyst?*, *Fluid?*) in GUI & Jade.
- **Full Bilingual Support** — Native English (`en_us`) and French (`fr_fr`).

---

## Changelog (`v0.3.0`)

### Added
- **Mekanism-Style Auto-Output Side Config on all 9 Single-Block Machines**: Collapsible left-side GUI panel with live 3×3 mini-preview, relative 6-face grid (`Top`, `Bottom`, `Front`, `Back`, `Left`, `Right`) with cardinal direction & neighbor block tooltips, `Auto: ON/OFF` master switch, `All`/`Clear` buttons, EMI exclusion zone, Jade tooltip, NBT persistence, and direct machine-to-machine chaining.
- **Multiblock Failure Diagnostics**: Formed multiblocks clearly report missing structural tier, catalyst, or fluid in both GUI and Jade.
- **Universal Redstone Control Port & Electric Heater Port**: Drop-in wall ports for all multiblocks without lowering structural tier, plus Redstone pause on single-block machines.
- **Fluid Purge Button**: One-click tank purge across all 16 fluid-handling machine/multiblock GUIs.
- **Multiblock Constructor Upgrades**: Safe disassembly mode (`Shift + Right-Click` in air) and 90° single-block machine rotation.
- **5 Upgradable Botany Pots Farmlands (`T1 → T9`)** and customizable Skyblock spawn (`/be_island setspawn`).
- **Client 3D Render Config (`ERConfig.CLIENT`)**: Toggle animations, ambient particles, lightweight mode, and render distance.
- **Adaptive Backoff** on idle machines & output ports to save server TPS.

### Fixed
- **Powah × Pipez Compatibility (`PowahPipezCompatMixin`)**: Energizing Rods now place cleanly directly onto Pipez Energy & Universal Pipes.
- **Skyblock World Preset Lock**: Defaults to `entropic_research:skyblock` (with Superflat option) and disables Phantoms/fire spread by default.
- **Anti-Duplication Safeguards**: Idempotent `dropContents` across single-block machines and multiblocks.
- Expanded automated GameTest suite to **23 tests** (all passing).
