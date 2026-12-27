# CurseForge Listing — Beyond Entropy (Modpack)

- **Project Name**: `Beyond Entropy`
- **Summary**: `An expert technomagic Skyblock modpack (T0–T12) for NeoForge 1.21.1 — no Create, no GregTech, 598 bilingual EN/FR quests, 15 custom animated multiblocks, and native Rust performance.`
- **Primary Category**: `Skyblock`
- **Secondary Categories**: `Tech`, `Magic`, `Quests`, `Hardcore`
- **License**: `All Rights Reserved`
- **Source URL**: `https://github.com/KittywayGD/beyond-entropy`
- **Issues URL**: `https://github.com/KittywayGD/beyond-entropy/issues`
- **Icon**: `docs/curseforge/icons/beyond-entropy-icon.png` (512×512)
- **Primary File**: `Beyond-Entropy-0.3.0-curseforge.zip` *(built with `--cf-strict` once Entropic Research & RustOpt are approved)*
- **Additional File (Server Pack)**: `Beyond-Entropy-0.3.0-server.zip`

---

## Project Description (copy-paste to CurseForge)

# Beyond Entropy — Expert Technomagic Skyblock (Minecraft 1.21.1 · NeoForge)

**Beyond Entropy** is an expert **T0 → T12 technomagic Skyblock** modpack built around the custom core mod **Entropic Research** and accelerated natively by **RustOpt** — **without Create or GregTech**.

Start on a sculpted Skyblock island with an Entropic Sieve and progress through industrial metallurgy, cleanroom microelectronics, petrochemistry, **Botania** & **Ars Nouveau** arcane convergence, **Productive Bees** & **Hostile Neural Networks** bio-genetics, **Mekanism** nuclear physics, **Ad Astra** space logistics, **Draconic Evolution**, **Re:Avaritia**, and **OmniSequence: Transfinite** all the way to the colossal **13×13×13 Entropy Reverser Monument** and the **Heart of Beyond Entropy**.

## Highlights

- **Bilingual Native EN & FR** — **598 handcrafted FTB Quests** across **22 chapters** (T0–T12 main campaign + 8 dedicated mod branches) fully translated in English and French.
- **15 Custom Animated Multiblocks (`Entropic Research`)** — Upgradeable in-place across 6 structural tiers (`T1 → T11`), 47-state connected textures on formed structures, interactive 3D EMI blueprints, live failure diagnostics, and direct AE2 Pattern Provider attachment.
- **Mekanism-Style Single-Block Auto-Output** — Configure output sides directly in every single-block machine GUI for clean pipe-free machine chains.
- **Native Rust Optimization (`RustOpt`)** — Cross-platform SIMD + Rayon engine (Windows, Linux, macOS × `x86_64` & `ARM64`) keeping both client FPS and late-game server TPS smooth with zero JVM flags required.
- **Tightly Unified Progression** — 13 expert KubeJS scripts with full `#c:` metal unification, Skyblock resource loops, Botany Pots + 5 custom farmland tiers (`T1 → T9`), and verified recipe reachability.

## Requirements & Recommendations

- **Minecraft**: `1.21.1` · **NeoForge**: `21.1.268`
- **Java**: Java 21 LTS
- **RAM**: **6–8 GB** allocated recommended (Client & Dedicated Server)
- **World Creation**: Select the default **Beyond Entropy — Skyblock** world type (automatically pre-selected).

## Dedicated Server Pack

Download the attached **Server Pack** (`Beyond-Entropy-0.3.0-server.zip`) under *Additional Files*:
- Preconfigured `server.properties` (`level-type=entropic_research:skyblock`)
- Ready-to-run `start.sh` (Linux/macOS), `start.bat` (Windows), and `user_jvm_args.txt`
- Client-only mods automatically filtered out.

---

## Changelog (`v0.3.0`)

- **Entropic Research v0.3.0**: Added Mekanism-style Auto-Output Side Config to all 9 single-block machines, multiblock failure diagnostics (GUI + Jade), Redstone & Electric Heater Ports, Fluid Purge buttons, 5 upgradable Botany Pots farmland tiers (`T1 → T9`), customizable Skyblock spawn (`/be_island setspawn`), Powah × Pipez compatibility fix, and client 3D render config.
- **RustOpt v1.0.0 (Beyond Entropy Edition)**: Universal 6-platform native Rust SIMD + Rayon accelerator with adaptive MSPT/FPS governor and `/rustopt breakdown`.
- **Modpack QoL**: Added Xaero's Minimap, Xaero's World Map, Botany Pots & Botany Trees; fixed FTB Quests ampersand formatting; tightened T3 DNA & T5 Nitro progression gates; verified full T0–T12 recipe reachability.
