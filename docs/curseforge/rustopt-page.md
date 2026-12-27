# CurseForge Listing — RustOpt (Beyond Entropy Edition)

- **Project Name**: `RustOpt (Beyond Entropy Edition)`
- **Summary**: `Native Rust (SIMD + Rayon) server TPS & client FPS accelerator for NeoForge 1.21.1 — zero JVM flags required.`
- **Primary Category**: `Performance`
- **Secondary Categories**: `Server Utility`
- **License**: `MIT License`
- **Source URL**: `https://github.com/KittywayGD/beyond-entropy/tree/main/rustopt`
- **Issues URL**: `https://github.com/KittywayGD/beyond-entropy/issues`
- **Icon**: `docs/curseforge/icons/rustopt-icon.png` (512×512)
- **File to Upload**: `rustopt-1.0.0.jar` *(universal 6-platform JAR from GitHub Actions)*

---

## Project Description (copy-paste to CurseForge)

# RustOpt — Native Rust SIMD + Multithreading Accelerator (NeoForge 1.21.1)

**RustOpt** is a **Server (TPS/MSPT) and Client (FPS)** optimization mod for **Minecraft 1.21.1 (NeoForge)** that offloads heavy simulation and render-culling math to a native **Rust** library (`cdylib`) using **Rayon** multithreading and **SIMD** vectorization.

- **Zero JVM flags required** — works out-of-the-box on standard Java 21 LTS.
- **Universal 6-Platform JAR** — bundles signed SHA-256 verified native libraries for **Windows, Linux, and macOS (`x86_64` & `ARM64`)** with graceful fallback.
- **Thread-Safe 3-Phase Pipeline** — strictly separates Java snapshot → off-heap 64-byte-aligned Rust SIMD compute → main-thread delta apply (with `catch_unwind` FFI protection so Rust can never crash the JVM).
- **Modpack Friendly** — compatible with Lithium, Sodium, Iris, EntityCulling, FerriteCore, ModernFix, AE2, Productive Bees, and Ars Nouveau.

## Real-World Benchmark (733 Entities, alongside Lithium)

| Metric (`/tick query`) | RustOpt OFF (Lithium only) | RustOpt ON | Improvement |
| :--- | :---: | :---: | :---: |
| **Average MSPT** | `55.2 ms` | **`14.6 ms`** | **−73.6% (3.8× faster)** |
| **P95 MSPT** | `72.4 ms` | **`16.9 ms`** | **4.3× faster** |
| **Entity Collisions (`pushEntities`)** | `44.4%` | **`2.18%`** | **~20× faster** |

## 7 Built-In Native Accelerators

1. **O(N) Entity Collision Broadphase (Server)** — Lock-free flat 3D spatial grid + Rayon/SIMD repulsion while preserving `maxEntityCramming` and modded `doPush` overrides.
2. **Client SIMD Render & Crowd Culling (Client-Only)** — 6-plane frustum, projected angular size, smart 2×2×2 crowd density budgets, entity shadows, BlockEntities, and particle frame budgets (fully Sodium/Iris shadow-pass safe).
3. **Directional Chunk Prioritization & Burst Smoothing** — Sorts pending chunks by `distance²` + look direction in Rust SIMD and smooths single-player chunk bursts to eliminate frame freezes.
4. **Distance-Based Mob AI Throttling (Server)** — Keeps nearby, named, tamed, boss, combat, and modded-critical mobs at 20 Hz while gently stepping distant idle mobs to 10 Hz / 5 Hz.
5. **O(N) Spatial Item & XP Orb Merging (Server)** — Replaces vanilla O(N²) AABB scans while delegating merges to vanilla methods (zero item dupe or NBT risk).
6. **Adaptive MSPT/FPS Governor** — Automatically tightens culling/AI/AE2 budgets only under sustained load and restores them cleanly when load drops.
7. **Optional Mod Accelerators** — Automatic zero-dependency acceleration for **Applied Energistics 2** (`StorageService` SIMD diffing) and **Nuclear Radiation** when installed.

## Commands & Config

- `/rustopt hud [top_left|top_right|bottom_left|bottom_right]` — Live FPS / MSPT / Rust telemetry HUD (no OP required).
- `/rustopt stats` / `/rustopt breakdown` — Detailed microsecond profiling per accelerator.
- `/rustopt toggle` / `/rustopt reset` *(OP)* — Live ON/OFF benchmarking.
- Full configuration in `config/rustopt-common.toml`.

---

## Changelog (`v1.0.0`)

- Initial universal 6-platform release (`Windows`, `Linux`, `macOS` × `x86_64` & `ARM64`) for Minecraft `1.21.1` / NeoForge `21.1.268`.
- Fully decoupled per-subsystem Rust scratch buffers + shared `RwLock<Arc<ThreadPool>>` eliminating client/server contention in singleplayer.
- Single-pass server entity coordinator (`ServerEntityTickCoordinator`) and client render offloader.
- Adaptive MSPT/FPS governor (`[adaptive]` in `rustopt-common.toml`) and `/rustopt breakdown` command.
- Full compatibility safeguards for Sodium, Iris, EntityCulling, Applied Energistics 2, Ars Nouveau, and Productive Bees.
