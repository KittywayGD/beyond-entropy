# Guide complet de publication sur CurseForge — Beyond Entropy v0.3.0

CurseForge **interdit les fichiers `.jar` dans `overrides/mods/`** sur les Modpacks publics.
Il faut donc publier **3 projets CurseForge** dans cet ordre précis :

1. **RustOpt (Beyond Entropy Edition)** — `rustopt-1.0.0.jar` *(JAR universel 6 OS/Arch)*
2. **Entropic Research** — `entropic_research-0.3.0.jar`
3. **Beyond Entropy** — `Beyond-Entropy-0.3.0-curseforge.zip` *(0 `.jar` dans `overrides/mods/`, 100 % des mods référencés par `projectID` + `fileID`)* + `Beyond-Entropy-0.3.0-server.zip` *(Additional File : Server Pack)*

---

## Étape 1 — Générer le bundle universel sur GitHub Actions

> **Pourquoi via GitHub Actions ?** Le JAR universel de **RustOpt** embarque 6 bibliothèques natives Rust (`windows-x86_64`, `windows-aarch64`, `linux-x86_64`, `linux-aarch64`, `macos-x86_64`, `macos-aarch64`) qui doivent être compilées sur des runners natifs Windows/Linux/macOS.

1. Commit & push les changements sur `main` (et optionnellement pose le tag `v0.3.0`).
2. Sur GitHub → onglet **Actions** → workflow **`Export Universal Modpack (Beyond Entropy)`** → **Run workflow** :
   - `update_lock`: `true`
   - `er_cf_ref`: *(laisser vide pour cette Étape 1)*
   - `rustopt_cf_ref`: *(laisser vide pour cette Étape 1)*
   - `cf_strict`: `false`
3. Une fois le workflow vert (tous les 23 GameTests + tests Rust/JNI + `validate-pack.py` passés), télécharge l'artifact **`beyond-entropy-universal-export`**.
4. Il contient déjà :
   - `entropic_research-0.3.0.jar`
   - `rustopt-1.0.0.jar` *(universel 6/6 natifs vérifiés)*
   - `Beyond-Entropy-0.3.0-server.zip` *(prêt pour le Server Pack)*
   - `Beyond-Entropy-0.3.0.mrpack` *(prêt pour Modrinth / PrismLauncher)*

---

## Étape 2 — Publier les 2 mods sur CurseForge

### 2A. Créer & publier **RustOpt (Beyond Entropy Edition)**
- **Type de projet** : Minecraft → **Mods**
- **Icône** : `docs/curseforge/icons/rustopt-icon.png` *(512×512 PNG)*
- **Page & description** : copier-coller [`rustopt-page.md`](rustopt-page.md)
- **Licence** : `MIT License`
- **Code source** : `https://github.com/KittywayGD/beyond-entropy/tree/main/rustopt`
- **Catégories** : `Performance`, `Server Utility`
- **Fichier à uploader** : `rustopt-1.0.0.jar` *(celui issu de l'artifact GitHub Actions 6-OS !)*
  - **Game Versions** : `1.21.1`
  - **Mod Loader** : `NeoForge`
  - **Release Type** : `Release`
- **Note les IDs après approbation CurseForge** :
  - `Project ID` (visible dans la barre latérale droite "About Project") → ex. `1234567`
  - `File ID` (visible dans l'URL du fichier `/files/<FILE_ID>`) → ex. `7654321`

### 2B. Créer & publier **Entropic Research**
- **Type de projet** : Minecraft → **Mods**
- **Icône** : `docs/curseforge/icons/entropic-research-icon.png` *(512×512 PNG)*
- **Page & description** : copier-coller [`entropic-research-page.md`](entropic-research-page.md)
- **Licence** : `All Rights Reserved`
- **Code source** : `https://github.com/KittywayGD/beyond-entropy/tree/main/mod`
- **Catégories** : `Technology`, `Processing`, `Magic`, `Skyblock`
- **Fichier à uploader** : `entropic_research-0.3.0.jar`
  - **Game Versions** : `1.21.1`
  - **Mod Loader** : `NeoForge`
  - **Release Type** : `Release`
  - **Optional Dependencies** : `EMI`, `Jade`
- **Note les IDs après approbation CurseForge** :
  - `Project ID` → ex. `1234568`
  - `File ID` → ex. `7654322`

---

## Étape 3 — Générer l'archive Modpack CurseForge stricte (0 `.jar` dans `overrides/mods/`)

Les IDs CurseForge publiés sont désormais enregistrés dans `pack/manifest/modlist.json` :
- **RustOpt** : `projectID = 1910385`, `fileID = 10661554`
- **Entropic Research** : `projectID = 1910394`, `fileID = 10661607`

1. Lors des futures mises à jour, mets à jour `curseforge_file_id` dans `pack/manifest/modlist.json`, **OU** passe-les directement dans le workflow GitHub Actions :
2. Sur GitHub → **Actions** → **`Export Universal Modpack (Beyond Entropy)`** → **Run workflow** :
   - `update_lock`: `true`
   - `er_cf_ref`: *(optionnel, surcharge `modlist.json` — ex. `1910394:10661607`)*
   - `rustopt_cf_ref`: *(optionnel, surcharge `modlist.json` — ex. `1910385:10661554`)*
   - `cf_strict`: **`true`** *(activé par défaut — garantit 0 `.jar` dans `overrides/mods/` !)*
3. Télécharge l'artifact **`beyond-entropy-universal-export`** :
   - Vérifie dans `Beyond-Entropy-0.3.0-export-report.md` la mention **`PRÊT PUBLICATION CURSEFORGE (0 .jar dans overrides/mods/)`**.

---

## Étape 4 — Publier le Modpack **Beyond Entropy** sur CurseForge

- **Type de projet** : Minecraft → **Modpacks**
- **Icône** : `docs/curseforge/icons/beyond-entropy-icon.png` *(512×512 PNG)*
- **Page & description** : copier-coller [`beyond-entropy-modpack-page.md`](beyond-entropy-modpack-page.md)
- **Licence** : `All Rights Reserved`
- **Code source / Issues** : `https://github.com/KittywayGD/beyond-entropy`
- **Catégories** : `Skyblock`, `Tech`, `Magic`, `Hardcore` *(ou `Quests`)*
- **Fichier principal à uploader** : `Beyond-Entropy-0.3.0-curseforge.zip`
  - **Game Versions** : `1.21.1`
  - **Mod Loader** : `NeoForge`
  - **Release Type** : `Release`
- **Additional File (Server Pack)** : `Beyond-Entropy-0.3.0-server.zip`
  - À attacher via **"Upload Additional File"** sur la page du fichier principal `v0.3.0`.

---

## Checklist anti-rejet CurseForge

- [x] Icônes carrées `512×512` PNG (seuil CurseForge `>= 400×400`) pour les 3 projets
- [x] `neoforge.mods.toml` complet (`displayName`, `version`, `license`, `authors`, `logoFile`, `displayURL`, `issueTrackerURL`)
- [x] `RustOpt` universel **6 plateformes** (`windows`/`linux`/`macos` × `x86_64` & `aarch64`)
- [x] **0 `.jar`** dans `overrides/mods/` du Modpack `.zip` (garanti par `--cf-strict`)
- [x] `manifest.json` v1 + `modlist.html` + `overrides/{config,defaultconfigs,kubejs}` propres (sans `.DS_Store`, saves, logs ni options personnelles)
- [x] Tous les mods tiers verrouillés par `projectID` + `fileID` (`pack/manifest/cflock.json`, `unresolved: []`)
- [x] 23/23 GameTests + validation d'accessibilité des recettes (`validate-pack.py`) verts
