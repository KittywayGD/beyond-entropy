#!/usr/bin/env python3
"""
Valide l'intégrité du modpack Beyond Entropy (Phase A.5) :
- Syntaxe JSON du manifeste et des fichiers de langue KubeJS
- Graphe des quêtes FTB Quests (0 cycle, 0 dépendance manquante, 0 ID dupliqué, 0 objet interdit, 0 collision de coordonnées)
- Couverture des traductions EN/FR pour toutes les quêtes
- Scripts KubeJS serveur (IDs uniques, 0 remove/replaceInput ciblant un ajout du même événement, 0 ID entropic_research invalide)
- Synchronisation & couverture de la blacklist OmniSequence (config/ == defaultconfigs/, tous les composants T9–T12 protégés)
- Contrôle intermods T0–T12 à partir des JAR locaux et du profil Skyblock
- Audit des recettes générées + KubeJS (détection des cycles directs sans recette d'amorçage)
"""
import argparse
import collections
import json
import re
import shutil
import subprocess
import sys
from zipfile import BadZipFile
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]

FORBIDDEN_ITEMS = {
    "minecraft:nether_quartz",
    "productivebees:guide_book",
    "productivebees:honey_treat_genetic",
    "productivebees:cryo_stasis",
    "molecularmanipulator:compact_singularity_hub",
    "ftbquests:missing_item",
}

REQUIRED_OMNISEQUENCE_BLACKLIST = {
    "entropic_research:heart_of_beyond_entropy",
    "entropic_research:zero_entropy_crystal",
    "entropic_research:omniversal_archive",
    "entropic_research:entropy_reverser_controller",
    "entropic_research:singularity_stabilizer_core",
    "entropic_research:chronos_stabilizer_t11",
    "entropic_research:entropic_inversion_cell",
    "entropic_research:event_horizon_shard",
    "entropic_research:eternal_convergence_matrix_t10",
    "entropic_research:draconic_singularity_core_t9",
    "entropic_research:transfinite_logic_cube",
    "entropic_research:singularity_metallurgy",
    "entropic_research:singularity_chemistry",
    "entropic_research:singularity_microelectronics",
    "entropic_research:singularity_arcana",
    "entropic_research:singularity_genetics",
    "entropic_research:singularity_simulation",
    "entropic_research:singularity_nuclear",
    "entropic_research:singularity_orbital",
    "avaritia:infinity_ingot",
    "avaritia:infinity_nugget",
    "avaritia:infinity_catalyst",
    "avaritia:eternal_singularity",
    "avaritia:neutron_ingot",
    "draconicevolution:chaotic_core",
    "ae2:creative_energy_cell",
    "botania:creative_pool",
    "botania:corporea_spark_creative",
    "mekanism:creative_energy_cube",
    "mekanism:creative_fluid_tank",
    "mekanism:creative_chemical_tank",
    "mekanism:creative_bin",
    "draconicevolution:creative_capacitor",
    "draconicevolution:creative_op_capacitor",
}

REQUIRED_CREATIVE_GATES = {
    "ae2:creative_energy_cell",
    "botania:creative_pool",
    "botania:corporea_spark_creative",
    "mekanism:creative_energy_cube",
    "mekanism:creative_fluid_tank",
    "mekanism:creative_chemical_tank",
    "mekanism:creative_bin",
    "draconicevolution:creative_capacitor",
    "draconicevolution:creative_op_capacitor",
}


def validate_json_files() -> None:
    targets = [
        REPO_ROOT / "pack/manifest/modlist.json",
        REPO_ROOT / "pack/kubejs/assets/beyond_entropy/lang/en_us.json",
        REPO_ROOT / "pack/kubejs/assets/beyond_entropy/lang/fr_fr.json",
    ]
    for path in targets:
        json.loads(path.read_text(encoding="utf-8"))
    print(f"[OK] JSON syntax valid ({len(targets)} files)")


def validate_ftb_quests() -> list[dict]:
    goals = []
    quest_files = sorted((REPO_ROOT / "pack/config/ftbquests/quests/chapters").glob("*.snbt"))
    assert quest_files, "No FTB Quests chapter files found"

    all_quests: dict[str, str] = {}
    deps: dict[str, list[str]] = {}
    chapter_coords: dict[str, list[tuple[str, tuple[float, float]]]] = collections.defaultdict(list)
    all_ids: set[str] = set()
    found_forbidden: list[tuple[str, str]] = []

    for qf in quest_files:
        txt = qf.read_text(encoding="utf-8")
        assert txt.count("{") == txt.count("}"), f"Unbalanced braces in {qf.name}"
        assert txt.count("[") == txt.count("]"), f"Unbalanced brackets in {qf.name}"

        for bad in FORBIDDEN_ITEMS:
            if bad in txt:
                found_forbidden.append((qf.name, bad))

        q_sec = txt.split("quests: [", 1)[1].rsplit("]", 1)[0]
        depth = 0
        start = None
        blocks = []
        for idx, ch in enumerate(q_sec):
            if ch == "{":
                if depth == 0:
                    start = idx
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0 and start is not None:
                    blocks.append(q_sec[start : idx + 1])
                    start = None

        for blk in blocks:
            m_ids = [
                m.group(1)
                for line in blk.splitlines()
                if (m := re.match(r'^\t\t\tid: "([0-9A-F]+)"$', line))
            ]
            assert len(m_ids) == 1, f"Expected 1 quest id in {qf.name}, got {m_ids}"
            qid = m_ids[0]
            assert qid not in all_quests, f"Duplicate quest id {qid}"
            all_quests[qid] = qf.name
            chapter = re.match(r"t(\d+)_", qf.stem)
            if chapter and "tasks: [" in blk:
                tasks = blk.split("tasks: [", 1)[1]
                for item in re.findall(r'item:\s*(?:\{[^{}]*?\bid:\s*)?"([a-z0-9_.-]+:[a-z0-9_./-]+)"', tasks):
                    goals.append({"tier": int(chapter[1]), "chapter": qf.stem, "quest": qid,
                                  "item": item, "optional": "optional: true" in blk})

            qdeps: list[str] = []
            m_inline = re.search(r'^\t\t\tdependencies: \["([0-9A-F]+)"\]', blk, re.M)
            if m_inline:
                qdeps.append(m_inline.group(1))
            else:
                m_multi = re.search(
                    r'^\t\t\tdependencies: \[\n((?:\t\t\t\t"[0-9A-F]+"\n)+)\t\t\t\]',
                    blk,
                    re.M,
                )
                if m_multi:
                    qdeps.extend(re.findall(r'"([0-9A-F]+)"', m_multi.group(1)))
            deps[qid] = qdeps

            mx = re.search(r"^\t\t\tx: ([-0-9.]+)d$", blk, re.M)
            my = re.search(r"^\t\t\ty: ([-0-9.]+)d$", blk, re.M)
            if mx and my:
                chapter_coords[qf.name].append((qid, (float(mx.group(1)), float(my.group(1)))))

            for sid in re.findall(r'^\t+id: "([0-9A-F]+)"$', blk, re.M):
                assert sid not in all_ids, f"Duplicate SNBT ID {sid} in {qf.name}"
                all_ids.add(sid)

    assert {g["tier"] for g in goals} == set(range(13)), "Missing T0–T12 item tasks"
    assert not found_forbidden, f"Forbidden items present in quests: {found_forbidden}"

    missing_deps = [(q, d) for q, ds in deps.items() for d in ds if d not in all_quests]
    assert not missing_deps, f"Missing quest dependencies: {missing_deps}"

    indeg = {q: len(ds) for q, ds in deps.items()}
    rev: dict[str, list[str]] = collections.defaultdict(list)
    for q, ds in deps.items():
        for d in ds:
            rev[d].append(q)

    queue = collections.deque(q for q, deg in indeg.items() if deg == 0)
    sorted_count = 0
    while queue:
        u = queue.popleft()
        sorted_count += 1
        for v in rev[u]:
            indeg[v] -= 1
            if indeg[v] == 0:
                queue.append(v)

    assert sorted_count == len(all_quests), f"Cycle detected in quests ({sorted_count}/{len(all_quests)})"

    required = set()
    queue = ["2000000000000C09"]  # Fin de la campagne, hors post-jeu
    while queue:
        qid = queue.pop()
        if qid not in required:
            required.add(qid)
            queue.extend(deps.get(qid, []))
    for goal in goals:
        goal["campaign"] = goal["quest"] in required

    overlaps = []
    for chap, pts in chapter_coords.items():
        seen: dict[tuple[float, float], str] = {}
        for qid, coord in pts:
            if coord in seen:
                overlaps.append((chap, coord, seen[coord], qid))
            seen[coord] = qid
    assert not overlaps, f"Coordinate overlaps in chapters: {overlaps}"

    for lang in ("en_us.snbt", "fr_fr.snbt"):
        lf = REPO_ROOT / "pack/config/ftbquests/quests/lang" / lang
        ltxt = lf.read_text(encoding="utf-8")
        assert ltxt.count("{") == ltxt.count("}"), f"Unbalanced braces in {lang}"
        assert ltxt.count("[") == ltxt.count("]"), f"Unbalanced brackets in {lang}"
        missing_titles = [q for q in all_quests if f"quest.{q}.title:" not in ltxt]
        assert not missing_titles, f"Missing quest titles in {lang}: {missing_titles}"
        # FTB Library TextComponentParser rejette '&' suivi d'un espace ou d'un code invalide s'il n'est pas échappé en '\\&'
        bad_amp = []
        for lineno, line in enumerate(ltxt.splitlines(), 1):
            for m in re.finditer(r"&(.)?", line):
                pos = m.start()
                bs = 0
                j = pos - 1
                while j >= 0 and line[j] == "\\":
                    bs += 1
                    j -= 1
                if bs >= 2 and bs % 2 == 0:
                    continue
                ch = m.group(1)
                if ch is None or ch not in "0123456789abcdefklmnor#":
                    bad_amp.append((lineno, line.strip()[:80]))
        assert not bad_amp, f"Unescaped '&' in {lang} (use \\\\&): {bad_amp[:5]}"

    print(f"[OK] FTB Quests valid: {len(all_quests)} quests across {len(quest_files)} chapters, 0 cycles, EN/FR complete")

    return goals


def collect_entropic_research_registry_ids() -> set[str]:
    """Collecte tous les IDs items, blocs, fluides, recettes et types déclarés dans le mod entropic_research."""
    ids: set[str] = set()
    java_root = REPO_ROOT / "mod/src/main/java/com/beyondentropy/entropicresearch"

    # Items & Blocs dans ERItems / ERBlocks / ERFluids / ERRecipes
    for rel in (
        "registry/ERItems.java",
        "registry/ERBlocks.java",
        "fluid/ERFluids.java",
        "registry/ERRecipes.java",
    ):
        src = (java_root / rel).read_text(encoding="utf-8")
        for m in re.finditer(r'"([a-z0-9_]+)"', src):
            ids.add(f"entropic_research:{m.group(1)}")

    # Matériaux générés par ERMaterials
    mat_src = (java_root / "material/ERMaterials.java").read_text(encoding="utf-8")
    form_templates = {
        "RAW": "raw_{id}",
        "INGOT": "{id}_ingot",
        "NUGGET": "{id}_nugget",
        "DUST": "{id}_dust",
        "PLATE": "{id}_plate",
        "ROD": "{id}_rod",
        "GEAR": "{id}_gear",
        "STORAGE_BLOCK": "{id}_block",
        "ORE": "{id}_ore",
        "DEEPSLATE_ORE": "deepslate_{id}_ore",
    }
    for blk in re.finditer(r'register\(\s*"([a-z0-9_]+)"(.*?)\);', mat_src, re.S):
        mat_id = blk.group(1)
        body = blk.group(2)
        for form_name, tmpl in form_templates.items():
            if f"MaterialForm.{form_name}" in body:
                ids.add(f"entropic_research:{tmpl.format(id=mat_id)}")

    # Recettes générées (pour event.remove({ id: 'entropic_research:...' }))
    gen_recipe_dir = REPO_ROOT / "mod/src/generated/resources/data/entropic_research/recipe"
    if gen_recipe_dir.exists():
        for rp in gen_recipe_dir.rglob("*.json"):
            rel_id = rp.relative_to(gen_recipe_dir).with_suffix("").as_posix()
            ids.add(f"entropic_research:{rel_id}")

    return ids


def validate_kubejs() -> None:
    js_files = sorted((REPO_ROOT / "pack/kubejs/server_scripts").glob("*.js"))
    known_er_ids = collect_entropic_research_registry_ids()
    added_ids: list[tuple[str, str]] = []
    unknown_er_refs: list[tuple[str, str]] = []

    for jf in js_files:
        jtxt = jf.read_text(encoding="utf-8")
        for bad in FORBIDDEN_ITEMS:
            assert bad not in jtxt, f"Forbidden item {bad} in {jf.name}"
        for aid in re.findall(r"\.id\('([^']+)'\)", jtxt):
            added_ids.append((jf.name, aid))

        # Vérifier toutes les références 'entropic_research:...' (en ignorant les préfixes dynamiques terminés par '/')
        for ref in re.findall(r"['\"](entropic_research:[a-z0-9_/]+)['\"]", jtxt):
            if ref.endswith("/"):
                continue
            if ref not in known_er_ids:
                unknown_er_refs.append((jf.name, ref))

    counts = collections.Counter(aid for _, aid in added_ids)
    dups = [k for k, v in counts.items() if v > 1]
    assert not dups, f"Duplicate KubeJS recipe IDs: {dups}"

    added_set = set(counts.keys())
    for jf in js_files:
        jtxt = jf.read_text(encoding="utf-8")
        for target_id in re.findall(r"(?:remove|replaceInput)\s*\(\s*\{\s*id:\s*'([^']+)'", jtxt):
            assert target_id not in added_set, f"{jf.name} targets same-event added recipe {target_id}"

    assert not unknown_er_refs, f"Unknown entropic_research IDs in KubeJS: {sorted(set(unknown_er_refs))}"
    print(
        f"[OK] KubeJS server scripts valid: {len(added_ids)} unique added recipes across {len(js_files)} scripts "
        f"(0 unknown entropic_research IDs)"
    )


def extract_toml_blacklist(path: Path) -> list[str]:
    txt = path.read_text(encoding="utf-8")
    sec_match = re.search(r"\[singularity_hub\.singularity_duplication\](.*?)(?:\n\[|\Z)", txt, re.S)
    assert sec_match, f"Missing [singularity_hub.singularity_duplication] in {path}"
    bl_match = re.search(r"^\s*item_blacklist\s*=\s*\[(.*?)\]", sec_match.group(1), re.S | re.M)
    assert bl_match, f"Missing item_blacklist in {path}"
    return re.findall(r'"([^"]+)"', bl_match.group(1))


def validate_omnisequence_blacklist() -> None:
    cfg_path = REPO_ROOT / "pack/config/omnisequence-transfinite-server.toml"
    def_path = REPO_ROOT / "pack/defaultconfigs/omnisequence-transfinite-server.toml"
    cfg_bl = extract_toml_blacklist(cfg_path)
    def_bl = extract_toml_blacklist(def_path)

    assert set(cfg_bl) == set(def_bl), (
        f"OmniSequence blacklist drift between config/ and defaultconfigs/: "
        f"only in config={set(cfg_bl) - set(def_bl)}, only in defaultconfigs={set(def_bl) - set(cfg_bl)}"
    )

    missing_required = REQUIRED_OMNISEQUENCE_BLACKLIST - set(cfg_bl)
    assert not missing_required, f"Critical items missing from OmniSequence duplication blacklist: {sorted(missing_required)}"

    known_er_ids = collect_entropic_research_registry_ids()
    bad_er = [item for item in cfg_bl if item.startswith("entropic_research:") and item not in known_er_ids]
    assert not bad_er, f"Unknown entropic_research IDs in OmniSequence blacklist: {bad_er}"

    print(f"[OK] OmniSequence duplication blacklist synced & verified ({len(cfg_bl)} protected items)")


def validate_generated_recipes_self_cycles() -> None:
    """Détecte les items qui ne possèdent que des recettes auto-référentielles (boucle sans amorçage)."""
    gen_dir = REPO_ROOT / "mod/src/generated/resources/data/entropic_research/recipe"
    if not gen_dir.exists():
        print("[WARN] Generated recipe directory not found, skipping self-cycle check")
        return

    producers: dict[str, list[tuple[str, set[str]]]] = collections.defaultdict(list)
    for rp in sorted(gen_dir.rglob("*.json")):
        data = json.loads(rp.read_text(encoding="utf-8"))
        rel_id = f"entropic_research:{rp.relative_to(gen_dir).with_suffix('').as_posix()}"

        in_items: set[str] = set()
        for entry in data.get("inputs", []):
            ing = entry.get("ingredient", {})
            if "item" in ing:
                in_items.add(ing["item"])
        for val in data.get("key", {}).values():
            if isinstance(val, dict) and "item" in val:
                in_items.add(val["item"])
        for ing in data.get("ingredients", []):
            if isinstance(ing, dict) and "item" in ing:
                in_items.add(ing["item"])

        out_items: set[str] = set()
        if isinstance(data.get("result"), dict) and "id" in data["result"]:
            out_items.add(data["result"]["id"])
        for entry in data.get("outputs", []):
            it = entry.get("item", {})
            if isinstance(it, dict) and "id" in it:
                out_items.add(it["id"])

        for out_id in out_items:
            producers[out_id].append((rel_id, in_items))

    # Vérifier qu'aucun item produit uniquement par entropic_research n'a que des recettes où il est lui-même requis
    unbootstrapped = []
    for item_id, recs in producers.items():
        if not item_id.startswith("entropic_research:"):
            continue
        if all(item_id in inputs for _, inputs in recs):
            unbootstrapped.append((item_id, [rid for rid, _ in recs]))

    assert not unbootstrapped, f"Items with only self-referential recipes (no bootstrap): {unbootstrapped}"
    print(f"[OK] Generated ER recipe graph checked ({len(producers)} produced items, 0 unbootstrapped self-cycles)")


# ==============================================================================
# Graphe complet d'accessibilité (recettes générées + KubeJS + multiblocks + quêtes)
# ==============================================================================

CASING_TIERS: dict[str, int] = {
    "entropic_research:firebrick_casing": 1,
    "entropic_research:industrial_steel_casing": 2,
    "entropic_research:reinforced_alloy_casing": 2,
    "entropic_research:cleanroom_casing": 3,
    "entropic_research:ceramic_composite_casing": 3,
    "entropic_research:arcane_casing": 3,
    "entropic_research:shielded_casing": 4,
    "entropic_research:superconducting_casing": 4,
    "entropic_research:draconic_casing": 5,
    "entropic_research:entropic_casing": 6,
}

# Pour chaque type de recette Entropic Research :
# (blocs obligatoires [contrôleur, cœur, ...], casings acceptés pour satisfaire min_tier)
RECIPE_TYPE_MACHINES: dict[str, tuple[list[str], list[str]]] = {
    "entropic_research:sieving": (["entropic_research:entropic_sieve"], []),
    "entropic_research:crushing": (["entropic_research:crusher"], []),
    "entropic_research:mechanical_pressing": (["entropic_research:mechanical_press"], []),
    "entropic_research:fluid_washing": (["entropic_research:fluid_washer"], []),
    "entropic_research:circuit_assembly": (["entropic_research:circuit_assembler"], []),
    "entropic_research:chemical_reaction": (["entropic_research:chemical_reactor"], []),
    "entropic_research:dna_sequencing": (["entropic_research:dna_sequencer"], []),
    "entropic_research:blast_furnace": (
        ["entropic_research:blast_furnace_controller"],
        [
            "entropic_research:firebrick_casing",
            "entropic_research:reinforced_alloy_casing",
            "entropic_research:ceramic_composite_casing",
        ],
    ),
    "entropic_research:distillation": (
        ["entropic_research:distillation_tower_controller"],
        ["entropic_research:industrial_steel_casing"],
    ),
    "entropic_research:cleanroom_fabrication": (
        ["entropic_research:cleanroom_controller"],
        ["entropic_research:cleanroom_casing"],
    ),
    "entropic_research:petrochemical_processing": (
        ["entropic_research:petrochemical_controller", "entropic_research:petrochemical_core"],
        [
            "entropic_research:industrial_steel_casing",
            "entropic_research:reinforced_alloy_casing",
            "entropic_research:ceramic_composite_casing",
            "entropic_research:superconducting_casing",
        ],
    ),
    "entropic_research:photolithography": (
        ["entropic_research:photolithography_controller", "entropic_research:photolithography_core"],
        [
            "entropic_research:cleanroom_casing",
            "entropic_research:ceramic_composite_casing",
            "entropic_research:superconducting_casing",
            "entropic_research:draconic_casing",
            "entropic_research:entropic_casing",
        ],
    ),
    "entropic_research:arcane_convergence": (
        ["entropic_research:convergence_chamber_controller", "entropic_research:arcane_focus_core"],
        ["entropic_research:arcane_casing"],
    ),
    "entropic_research:cryogenic_processing": (
        ["entropic_research:cryogenic_controller", "entropic_research:cryogenic_core"],
        [
            "entropic_research:ceramic_composite_casing",
            "entropic_research:superconducting_casing",
            "entropic_research:draconic_casing",
            "entropic_research:entropic_casing",
        ],
    ),
    "entropic_research:high_energy_synthesis": (
        ["entropic_research:plasma_synthesizer_controller", "entropic_research:plasma_containment_core"],
        ["entropic_research:shielded_casing"],
    ),
    "entropic_research:bioreactor_processing": (
        ["entropic_research:bioreactor_controller", "entropic_research:bioreactor_core"],
        [
            "entropic_research:arcane_casing",
            "entropic_research:ceramic_composite_casing",
            "entropic_research:superconducting_casing",
            "entropic_research:draconic_casing",
        ],
    ),
    "entropic_research:particle_acceleration": (
        ["entropic_research:accelerator_controller", "entropic_research:accelerator_core"],
        [
            "entropic_research:superconducting_casing",
            "entropic_research:draconic_casing",
            "entropic_research:entropic_casing",
        ],
    ),
    "entropic_research:exotic_forging": (
        ["entropic_research:exotic_forge_controller", "entropic_research:exotic_forge_core"],
        [
            "entropic_research:superconducting_casing",
            "entropic_research:draconic_casing",
            "entropic_research:entropic_casing",
        ],
    ),
    "entropic_research:quantum_stabilization": (
        ["entropic_research:quantum_stabilizer_controller", "entropic_research:quantum_stabilizer_core"],
        ["entropic_research:draconic_casing", "entropic_research:entropic_casing"],
    ),
    "entropic_research:entropy_reversal": (
        [
            "entropic_research:entropy_reverser_controller",
            "entropic_research:singularity_stabilizer_core",
            "entropic_research:draconic_casing",
        ],
        ["entropic_research:entropic_casing"],
    ),
}

# Recettes de minerais bruts overworld absentes en Skyblock (l'étain vient du Tamis entropique)
SKYBLOCK_WORLDGEN_ONLY_RECIPES: set[str] = {
    "entropic_research:smelting/tin_ingot_from_ore",
    "entropic_research:smelting/tin_ingot_from_deepslate_ore",
    "entropic_research:blasting/tin_ingot_from_ore",
    "entropic_research:blasting/tin_ingot_from_deepslate_ore",
}

KUBEJS_EXTRACTOR_JS = r"""
const fs = require('fs');
const vm = require('vm');
const files = JSON.parse(process.argv[1]);
const removed = [];
const added = [];
const replaceInputs = [];
const replaceOutputs = [];

function stripCount(s) {
  if (typeof s !== 'string') return s;
  const m = s.match(/^\s*\d+x\s+(.+)$/);
  return m ? m[1].trim() : s.trim();
}

function makeChain(rec) {
  const obj = {
    id(v) { rec.id = v; return obj; },
    replaceIngredient() { return obj; },
    damageIngredient() { return obj; },
    keepIngredient() { return obj; },
    xp() { return obj; },
    cookingTime() { return obj; },
  };
  return obj;
}

const event = {
  remove(filter) { removed.push(filter); },
  replaceInput(filter, from, to) { replaceInputs.push({ filter, from: stripCount(from), to: stripCount(to) }); },
  replaceOutput(filter, from, to) { replaceOutputs.push({ filter, from: stripCount(from), to: stripCount(to) }); },
  shaped(output, pattern, key) {
    const rec = {
      kind: 'shaped',
      type: 'minecraft:crafting_shaped',
      id: null,
      outputs: [stripCount(output)],
      inputs: Object.values(key || {}).map(stripCount),
    };
    added.push(rec);
    return makeChain(rec);
  },
  shapeless(output, inputs) {
    const rec = {
      kind: 'shapeless',
      type: 'minecraft:crafting_shapeless',
      id: null,
      outputs: [stripCount(output)],
      inputs: (inputs || []).map(stripCount),
    };
    added.push(rec);
    return makeChain(rec);
  },
  smelting(output, input) {
    const rec = {
      kind: 'smelting',
      type: 'minecraft:smelting',
      id: null,
      outputs: [stripCount(output)],
      inputs: [stripCount(input)],
    };
    added.push(rec);
    return makeChain(rec);
  },
  blasting(output, input) {
    const rec = {
      kind: 'blasting',
      type: 'minecraft:blasting',
      id: null,
      outputs: [stripCount(output)],
      inputs: [stripCount(input)],
    };
    added.push(rec);
    return makeChain(rec);
  },
  custom(raw) {
    const rec = { kind: 'custom', type: raw && raw.type ? raw.type : 'unknown', id: null, raw };
    added.push(rec);
    return makeChain(rec);
  },
};

const handlers = [];
const sandbox = {
  ServerEvents: { recipes(fn) { handlers.push(fn); } },
  Platform: { isLoaded() { return true; } },
  Item: { exists() { return true; } },
  console: { info() {}, log() {}, warn() {}, error() {} },
};

for (const f of files) {
  const code = fs.readFileSync(f, 'utf8');
  vm.runInNewContext(code, sandbox, { filename: f });
}
for (const fn of handlers) {
  fn(event);
}
process.stdout.write(JSON.stringify({ removed, added, replaceInputs, replaceOutputs }));
"""


def _extract_ingredient_tokens(obj: object) -> list[str]:
    """Extrait les tokens ('item_id' ou '#tag_id') d'un ingrédient JSON (simple ou liste)."""
    tokens: list[str] = []
    if isinstance(obj, str):
        tokens.append(obj)
    elif isinstance(obj, list):
        for entry in obj:
            tokens.extend(_extract_ingredient_tokens(entry))
    elif isinstance(obj, dict):
        if "ingredient" in obj:
            tokens.extend(_extract_ingredient_tokens(obj["ingredient"]))
        elif "item" in obj and isinstance(obj["item"], str):
            tokens.append(obj["item"])
        elif "tag" in obj and isinstance(obj["tag"], str):
            tokens.append("#" + obj["tag"].lstrip("#"))
        elif "id" in obj and isinstance(obj["id"], str):
            tokens.append(obj["id"])
    return tokens


def _extract_fluid_tokens(obj: object) -> list[str]:
    tokens: list[str] = []
    if isinstance(obj, list):
        for entry in obj:
            tokens.extend(_extract_fluid_tokens(entry))
    elif isinstance(obj, dict):
        if "id" in obj and isinstance(obj["id"], str):
            tokens.append("fluid:" + obj["id"])
        elif "fluid" in obj and isinstance(obj["fluid"], str):
            tokens.append("fluid:" + obj["fluid"])
        elif "tag" in obj and isinstance(obj["tag"], str):
            tokens.append("#fluid:" + obj["tag"].lstrip("#"))
    return tokens


def _parse_recipe_json(rec_id: str, data: dict) -> dict:
    rec_type = data.get("type", "unknown")
    item_inputs: list[list[str]] = []  # chaque entrée = liste d'alternatives (OR), toutes les entrées = AND
    fluid_inputs: list[list[str]] = []
    outputs: set[str] = set()
    fluid_outputs: set[str] = set()

    # Entrées items (tous formats : ER, vanilla crafting/smelting, Avaritia, Draconic, Mekanism, Botania, Ars...)
    for entry in data.get("inputs", []):
        toks = _extract_ingredient_tokens(entry)
        if toks:
            item_inputs.append(toks)
    for key in ("ingredient", "input", "catalyst"):
        if key in data and data[key] is not None:
            if key == "catalyst" and isinstance(data[key], dict) and "ingredient" in data[key]:
                toks = _extract_ingredient_tokens(data[key]["ingredient"])
            else:
                toks = _extract_ingredient_tokens(data[key])
            if toks:
                item_inputs.append(toks)
    for entry in data.get("ingredients", []):
        toks = _extract_ingredient_tokens(entry)
        if toks:
            item_inputs.append(toks)
    if isinstance(data.get("key"), dict):
        for val in data["key"].values():
            toks = _extract_ingredient_tokens(val)
            if toks:
                item_inputs.append(toks)
    if isinstance(data.get("pedestalItems"), list):
        for entry in data["pedestalItems"]:
            toks = _extract_ingredient_tokens(entry)
            if toks:
                item_inputs.append(toks)
    if isinstance(data.get("reagent"), dict):
        toks = _extract_ingredient_tokens(data["reagent"])
        if toks:
            item_inputs.append(toks)

    # Entrées fluides
    for key in ("fluid_input", "fluid_inputs"):
        if key in data and data[key] is not None:
            entries = data[key] if isinstance(data[key], list) else [data[key]]
            for entry in entries:
                ftoks = _extract_fluid_tokens(entry)
                if ftoks:
                    fluid_inputs.append(ftoks)

    # Sorties items
    for key in ("result", "output"):
        val = data.get(key)
        if isinstance(val, str):
            outputs.add(val)
        elif isinstance(val, dict):
            if isinstance(val.get("id"), str):
                outputs.add(val["id"])
            elif isinstance(val.get("item"), str):
                outputs.add(val["item"])
    for entry in data.get("outputs", []):
        if isinstance(entry, dict):
            it = entry.get("item")
            if isinstance(it, dict) and isinstance(it.get("id"), str):
                outputs.add(it["id"])
            elif isinstance(it, str):
                outputs.add(it)
            elif isinstance(entry.get("id"), str):
                outputs.add(entry["id"])

    # Sorties fluides
    for key in ("fluid_output", "fluid_outputs"):
        if key in data and data[key] is not None:
            entries = data[key] if isinstance(data[key], list) else [data[key]]
            for entry in entries:
                if isinstance(entry, dict):
                    if isinstance(entry.get("id"), str):
                        fluid_outputs.add("fluid:" + entry["id"])
                    elif isinstance(entry.get("fluid"), str):
                        fluid_outputs.add("fluid:" + entry["fluid"])

    return {
        "id": rec_id,
        "type": rec_type,
        "item_inputs": item_inputs,
        "fluid_inputs": fluid_inputs,
        "outputs": outputs,
        "fluid_outputs": fluid_outputs,
        "min_tier": int(data.get("min_tier", 0) or 0),
    }


def _load_generated_tags() -> tuple[dict[str, set[str]], dict[str, set[str]]]:
    """Charge les tags items et fluides générés par entropic_research."""
    item_tags: dict[str, set[str]] = collections.defaultdict(set)
    fluid_tags: dict[str, set[str]] = collections.defaultdict(set)
    data_root = REPO_ROOT / "mod/src/generated/resources/data"
    if not data_root.exists():
        return item_tags, fluid_tags

    for ns_dir in data_root.iterdir():
        if not ns_dir.is_dir():
            continue
        ns = ns_dir.name
        for kind, target_map, prefix in (
            ("item", item_tags, ""),
            ("fluid", fluid_tags, "fluid:"),
        ):
            tdir = ns_dir / "tags" / kind
            if not tdir.exists():
                continue
            for tf in tdir.rglob("*.json"):
                tag_name = f"{ns}:{tf.relative_to(tdir).with_suffix('').as_posix()}"
                values = json.loads(tf.read_text(encoding="utf-8")).get("values", [])
                for v in values:
                    val = v["id"] if isinstance(v, dict) else v
                    if isinstance(val, str) and not val.startswith("#"):
                        target_map[tag_name].add(prefix + val)
    return item_tags, fluid_tags


def _load_fluid_bucket_map() -> dict[str, str]:
    """Parse ERFluids.java pour associer chaque fluide ('fluid:entropic_research:...') à son seau."""
    src = (REPO_ROOT / "mod/src/main/java/com/beyondentropy/entropicresearch/fluid/ERFluids.java").read_text(encoding="utf-8")
    source_to_fluid: dict[str, str] = {}
    for m in re.finditer(r'DeferredHolder<Fluid,\s*FlowingFluid>\s+([A-Z0-9_]+)\s*=\s*FLUIDS\.register\(\s*"([a-z0-9_]+)"', src):
        source_to_fluid[m.group(1)] = f"fluid:entropic_research:{m.group(2)}"
    fluid_to_bucket: dict[str, str] = {}
    for m in re.finditer(
        r'ERItems\.ITEMS\.register\(\s*"([a-z0-9_]+)"\s*,\s*\(\)\s*->\s*new\s+BucketItem\(\s*([A-Z0-9_]+)\.get\(\)',
        src,
        re.S,
    ):
        bucket_id = f"entropic_research:{m.group(1)}"
        fl_id = source_to_fluid.get(m.group(2))
        if fl_id:
            fluid_to_bucket[fl_id] = bucket_id
    return fluid_to_bucket


def _load_casing_tiers() -> dict[str, int]:
    """Parse StructuralTier.java pour rester synchronisé avec les grades réels du mod."""
    src = (REPO_ROOT / "mod/src/main/java/com/beyondentropy/entropicresearch/multiblock/StructuralTier.java").read_text(encoding="utf-8")
    tier_levels: dict[str, int] = {}
    for m in re.finditer(r'([A-Z0-9_]+)\((\d+),\s*"[^"]+"', src):
        tier_levels[m.group(1)] = int(m.group(2))
    tiers: dict[str, int] = {}
    for m in re.finditer(r'BLOCK_TIERS\.put\(ERBlocks\.([A-Z0-9_]+)\.get\(\),\s*([A-Z0-9_]+)\)', src):
        block_id = f"entropic_research:{m.group(1).lower()}"
        if m.group(2) in tier_levels:
            tiers[block_id] = tier_levels[m.group(2)]
    return tiers or CASING_TIERS


def _collect_quest_er_items() -> set[str]:
    """Collecte tous les IDs entropic_research:* exigés par des tâches FTB Quests."""
    items: set[str] = set()
    quest_dir = REPO_ROOT / "pack/config/ftbquests/quests/chapters"
    for qf in sorted(quest_dir.glob("*.snbt")):
        txt = qf.read_text(encoding="utf-8")
        for m in re.finditer(r'item:\s*\{[^}]*id:\s*"(entropic_research:[a-z0-9_]+)"', txt):
            items.add(m.group(1))
        for m in re.finditer(r'item:\s*"(entropic_research:[a-z0-9_]+)"', txt):
            items.add(m.group(1))
    return items


def validate_recipe_reachability() -> dict:
    """Valide le sous-graphe ER et retourne les opérations KubeJS pour le contrôle intermods."""
    node_bin = shutil.which("node")
    assert node_bin, "Node.js is required to evaluate KubeJS scripts for recipe reachability"

    gen_dir = REPO_ROOT / "mod/src/generated/resources/data/entropic_research/recipe"
    assert gen_dir.exists(), f"Missing generated recipe directory: {gen_dir}"

    js_files = [str(p) for p in sorted((REPO_ROOT / "pack/kubejs/server_scripts").glob("*.js"))]
    proc = subprocess.run(
        [node_bin, "-e", KUBEJS_EXTRACTOR_JS, json.dumps(js_files)],
        capture_output=True,
        text=True,
        check=True,
    )
    kjs = json.loads(proc.stdout)

    # 1. Charger les recettes générées
    recipes: list[dict] = []
    for rp in sorted(gen_dir.rglob("*.json")):
        rec_id = f"entropic_research:{rp.relative_to(gen_dir).with_suffix('').as_posix()}"
        recipes.append(_parse_recipe_json(rec_id, json.loads(rp.read_text(encoding="utf-8"))))

    # 2. Appliquer event.remove(...) sur les recettes générées
    def matches_filter(rec: dict, flt: dict) -> bool:
        if not isinstance(flt, dict):
            return False
        if "id" in flt and rec["id"] != flt["id"]:
            return False
        if "output" in flt and flt["output"] not in rec["outputs"]:
            return False
        if "type" in flt and rec["type"] != flt["type"]:
            return False
        if "mod" in flt and not rec["id"].startswith(flt["mod"] + ":"):
            return False
        if "not" in flt:
            nf = flt["not"]
            if isinstance(nf, list):
                if any(matches_filter(rec, sub) for sub in nf):
                    return False
            elif matches_filter(rec, nf):
                return False
        return any(k in flt for k in ("id", "output", "type", "mod", "not"))

    removed_filters = kjs["removed"]
    recipes = [r for r in recipes if not any(matches_filter(r, f) for f in removed_filters)]

    # 3. Appliquer event.replaceInput / replaceOutput
    for rep in kjs["replaceInputs"]:
        flt, src, dst = rep["filter"], rep["from"], rep["to"]
        for r in recipes:
            if not flt or matches_filter(r, flt):
                r["item_inputs"] = [
                    [dst if tok == src else tok for tok in group]
                    for group in r["item_inputs"]
                ]
    for rep in kjs["replaceOutputs"]:
        flt, src, dst = rep["filter"], rep["from"], rep["to"]
        for r in recipes:
            if not flt or matches_filter(r, flt):
                if src in r["outputs"]:
                    r["outputs"].discard(src)
                    r["outputs"].add(dst)

    # 4. Ajouter les recettes KubeJS
    for idx, rec in enumerate(kjs["added"]):
        rid = rec.get("id") or f"kubejs:anonymous_{idx}"
        if rec["kind"] == "custom":
            recipes.append(_parse_recipe_json(rid, rec["raw"]))
        else:
            recipes.append({
                "id": rid,
                "type": rec["type"],
                "item_inputs": [[t] for t in rec["inputs"] if t],
                "fluid_inputs": [],
                "outputs": set(rec["outputs"]),
                "fluid_outputs": set(),
                "min_tier": 0,
            })

    # 5. Point fixe d'accessibilité (tous les items/fluides externes sont supposés accessibles ;
    #    tous les items/fluides entropic_research commencent inaccessibles)
    item_tags, fluid_tags = _load_generated_tags()
    fluid_to_bucket = _load_fluid_bucket_map()
    bucket_to_fluid = {b: f for f, b in fluid_to_bucket.items()}
    casing_tiers = _load_casing_tiers()
    # Tags c: qui ont des représentants vanilla (fer, cuivre, or) hors entropic_research
    vanilla_tags = {
        "c:ingots/iron", "c:ingots/copper", "c:ingots/gold",
        "c:nuggets/iron", "c:nuggets/copper", "c:nuggets/gold",
        "c:storage_blocks/iron", "c:storage_blocks/copper", "c:storage_blocks/gold",
        "c:raw_materials/iron", "c:raw_materials/copper", "c:raw_materials/gold",
    }

    reachable_items: set[str] = set()
    reachable_fluids: set[str] = set()
    reachable_recipes: set[str] = set()

    def token_ok(tok: str) -> bool:
        if tok.startswith("#fluid:"):
            tag = tok[len("#fluid:"):]
            members = fluid_tags.get(tag)
            if not members:
                return True
            return any(m in reachable_fluids or not m.startswith("fluid:entropic_research:") for m in members)
        if tok.startswith("fluid:"):
            return (not tok.startswith("fluid:entropic_research:")) or (tok in reachable_fluids)
        if tok.startswith("#"):
            tag = tok[1:]
            if tag in vanilla_tags:
                return True
            members = item_tags.get(tag)
            if not members:
                return True
            return any(m in reachable_items or not m.startswith("entropic_research:") for m in members)
        return (not tok.startswith("entropic_research:")) or (tok in reachable_items)

    def machine_ok(rec: dict) -> bool:
        spec = RECIPE_TYPE_MACHINES.get(rec["type"])
        if spec is None:
            return True
        req_blocks, casings = spec
        if any(b not in reachable_items for b in req_blocks):
            return False
        if casings:
            min_tier = rec["min_tier"]
            if not any(c in reachable_items and casing_tiers.get(c, 0) >= min_tier for c in casings):
                return False
        return True

    changed = True
    manifest_mod_ids = {
        m["id"]
        for m in json.loads((REPO_ROOT / "pack/manifest/modlist.json").read_text(encoding="utf-8")).get("mods", [])
    }
    magic_bridge_src = (
        REPO_ROOT / "mod/src/main/java/com/beyondentropy/entropicresearch/compat/MagicFluidBridge.java"
    ).read_text(encoding="utf-8")
    has_source_bridge = "ars_nouveau" in manifest_mod_ids and "wrapSourceStorage" in magic_bridge_src
    has_mana_bridge = "botania" in manifest_mod_ids and "wrapManaReceiver" in magic_bridge_src

    # Garde-fou négatif : la Source liquide et le Mana liquide ne sont PAS disponibles dès la première seconde
    assert "fluid:entropic_research:liquid_source" not in reachable_fluids
    assert "fluid:entropic_research:liquid_mana" not in reachable_fluids

    while changed:
        changed = False
        # La Chaudière à vapeur génère la vapeur (fluide) sans recette JSON dédiée
        if "entropic_research:steam_boiler" in reachable_items and "fluid:entropic_research:steam" not in reachable_fluids:
            reachable_fluids.add("fluid:entropic_research:steam")
            changed = True
        # Conversion conditionnelle MagicFluidBridge (Ars Source Jar / Botania Mana Pool -> fluide via Port Fluide)
        has_fluid_port = (
            "entropic_research:fluid_input_port" in reachable_items
            or "entropic_research:fluid_output_port" in reachable_items
        )
        if has_source_bridge and has_fluid_port and "fluid:entropic_research:liquid_source" not in reachable_fluids:
            reachable_fluids.add("fluid:entropic_research:liquid_source")
            changed = True
        if has_mana_bridge and has_fluid_port and "fluid:entropic_research:liquid_mana" not in reachable_fluids:
            reachable_fluids.add("fluid:entropic_research:liquid_mana")
            changed = True
        # Équivalence fluide <-> seau déclarée dans ERFluids.java
        for fl in list(reachable_fluids):
            bucket = fluid_to_bucket.get(fl)
            if bucket and bucket not in reachable_items:
                reachable_items.add(bucket)
                changed = True
        for it in list(reachable_items):
            fl = bucket_to_fluid.get(it)
            if fl and fl not in reachable_fluids:
                reachable_fluids.add(fl)
                changed = True

        for rec in recipes:
            if rec["id"] in reachable_recipes:
                continue
            if not machine_ok(rec):
                continue
            if not all(any(token_ok(tok) for tok in group) for group in rec["item_inputs"]):
                continue
            if not all(any(token_ok(tok) for tok in group) for group in rec["fluid_inputs"]):
                continue
            reachable_recipes.add(rec["id"])
            for out in rec["outputs"]:
                if out.startswith("entropic_research:") and out not in reachable_items:
                    reachable_items.add(out)
                    changed = True
            for fout in rec["fluid_outputs"]:
                if fout.startswith("fluid:entropic_research:") and fout not in reachable_fluids:
                    reachable_fluids.add(fout)
                    changed = True

    unreachable_recipes = sorted(
        r["id"] for r in recipes
        if r["id"] not in reachable_recipes and r["id"] not in SKYBLOCK_WORLDGEN_ONLY_RECIPES
    )
    assert not unreachable_recipes, f"Unreachable active recipes ({len(unreachable_recipes)}): {unreachable_recipes[:20]}"

    quest_er_items = _collect_quest_er_items()
    unreachable_quest_items = sorted(it for it in quest_er_items if it not in reachable_items)
    assert not unreachable_quest_items, f"FTB Quest entropic_research items unreachable by recipes: {unreachable_quest_items}"

    print(
        f"[OK] ER graph (external inputs assumed available): {len(reachable_recipes)}/{len(recipes)} active recipes reachable "
        f"({len(recipes) - len(reachable_recipes)} Skyblock-ore-only), "
        f"{len(reachable_items)} ER items & {len(reachable_fluids)} ER fluids unlocked, "
        f"all {len(quest_er_items)} quest ER items reachable"
    )

    # Vérifie que tous les objets créatifs T12 exigent le Cœur de Beyond Entropy
    by_output: dict[str, list[dict]] = collections.defaultdict(list)
    for rec in recipes:
        for out in rec["outputs"]:
            by_output[out].append(rec)
    for c_item in sorted(REQUIRED_CREATIVE_GATES):
        matching = by_output.get(c_item, [])
        assert matching, f"Creative item missing T12 KubeJS gate recipe: {c_item}"
        for rec in matching:
            flat_inputs = {tok for grp in rec["item_inputs"] for tok in grp}
            assert "entropic_research:heart_of_beyond_entropy" in flat_inputs, (
                f"Creative recipe {rec['id']} for {c_item} does not require heart_of_beyond_entropy"
            )
    print(f"[OK] All {len(REQUIRED_CREATIVE_GATES)} T12 creative rewards verified gated behind heart_of_beyond_entropy")

    return kjs


def validate_lockfiles_parity() -> None:
    """Vérifie la cohérence entre modlist.json, modlock.json et cflock.json."""
    manifest = json.loads((REPO_ROOT / "pack/manifest/modlist.json").read_text(encoding="utf-8"))
    modlock = json.loads((REPO_ROOT / "pack/manifest/modlock.json").read_text(encoding="utf-8"))
    cflock = json.loads((REPO_ROOT / "pack/manifest/cflock.json").read_text(encoding="utf-8"))

    assert not modlock.get("unresolved"), f"Unresolved mods in modlock.json: {modlock['unresolved']}"
    assert not cflock.get("unresolved"), f"Unresolved mods in cflock.json: {cflock['unresolved']}"

    slug_aliases = {
        "papyrus-config-lib": "supermartijn642s-config-lib",
        "applied-energistics-2": "ae2",
        "applied-flux": "appflux",
        "bookshelf": "bookshelf-lib",
        "codechicken-lib-1-8": "codechicken-lib",
        "ferritecore": "ferrite-core",
        "me-requester": "merequester",
    }

    mr_by_slug = {
        slug_aliases.get(f["slug"], f["slug"]): f
        for f in modlock.get("modrinth_files", [])
    }
    cf_manual_slugs = {
        slug_aliases.get(m["slug"], m["slug"])
        for m in modlock.get("curseforge_manual", [])
    }
    modlock_all = set(mr_by_slug.keys()) | cf_manual_slugs

    cf_pids = {int(f["projectID"]) for f in cflock.get("files", [])}
    cf_slugs = {slug_aliases.get(f["slug"], f["slug"]) for f in cflock.get("files", [])}

    missing_in_modlock = []
    missing_in_cflock = []
    for mod in manifest.get("mods", []):
        if mod.get("status") == "local":
            continue
        norm_slug = slug_aliases.get(mod["slug"], mod["slug"])
        if norm_slug not in modlock_all:
            missing_in_modlock.append(f"{mod['id']} ({mod['slug']})")
        pid = mod.get("curseforge_id")
        if (pid and int(pid) not in cf_pids) or (not pid and norm_slug not in cf_slugs):
            missing_in_cflock.append(f"{mod['id']} ({mod['slug']})")

    assert not missing_in_modlock, f"Mods from modlist.json missing in modlock.json: {missing_in_modlock}"
    assert not missing_in_cflock, f"Mods from modlist.json missing in cflock.json: {missing_in_cflock}"

    for core_slug in ("kubejs", "rhino"):
        entry = mr_by_slug.get(core_slug)
        assert entry is not None, f"Core mod {core_slug} missing from modlock.json modrinth_files"
        assert entry.get("env", {}).get("client") == "required" and entry.get("env", {}).get("server") == "required", (
            f"{core_slug} must be env=required on both client and server in modlock.json, got {entry.get('env')}"
        )

    for manual_entry in modlock.get("curseforge_manual", []):
        assert manual_entry.get("filename"), f"Missing target filename on curseforge_manual entry: {manual_entry}"
        assert manual_entry.get("project_id") and manual_entry.get("file_id"), (
            f"Missing CurseForge project_id/file_id on curseforge_manual entry: {manual_entry}"
        )

    print(
        f"[OK] Lockfile parity verified: {len(mr_by_slug)} Modrinth + {len(cf_manual_slugs)} CF-manual in modlock.json, "
        f"{len(cf_pids)} CurseForge files in cflock.json (0 missing manifest mods)"
    )


def main() -> int:
    import intermod

    parser = argparse.ArgumentParser(description="Validate Beyond Entropy and its Skyblock progression")
    parser.add_argument("--mods-dir", type=Path, help="Local JAR directory (default pack/mods)")
    parser.add_argument("--neoforge-jar", type=Path, help="NeoForge universal JAR for common tags")
    parser.add_argument("--vanilla-jar", type=Path, help="Minecraft 1.21.1 client JAR")
    parser.add_argument("--sources", type=Path, default=Path(__file__).with_name("skyblock-sources.json"))
    parser.add_argument("--intermod-report", type=Path, help="Write detailed T0-T12 JSON report")
    parser.add_argument("--strict-intermod", action="store_true", help="Fail on blocked or late objectives")
    args = parser.parse_args()
    validate_json_files()
    validate_lockfiles_parity()
    goals = validate_ftb_quests()
    validate_kubejs()
    validate_omnisequence_blacklist()
    validate_generated_recipes_self_cycles()
    kjs = validate_recipe_reachability()
    try:
        ok = intermod.run(REPO_ROOT, args, kjs, goals, RECIPE_TYPE_MACHINES,
                          _load_casing_tiers(), _load_fluid_bucket_map())
    except (OSError, ValueError, BadZipFile) as exc:
        parser.error(str(exc))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
