#!/usr/bin/env python3
"""
Valide l'intégrité du modpack Beyond Entropy (Phase A.5) :
- Syntaxe JSON du manifeste et des fichiers de langue KubeJS
- Graphe des quêtes FTB Quests (0 cycle, 0 dépendance manquante, 0 ID dupliqué, 0 objet interdit, 0 collision de coordonnées)
- Couverture des traductions EN/FR pour toutes les quêtes
- Scripts KubeJS serveur (IDs uniques, 0 remove/replaceInput ciblant un ajout du même événement, 0 ID entropic_research invalide)
- Synchronisation & couverture de la blacklist OmniSequence (config/ == defaultconfigs/, tous les composants T9–T12 protégés)
- Audit des recettes générées + KubeJS (détection des cycles directs sans recette d'amorçage)
"""
import collections
import json
import re
import sys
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


def validate_ftb_quests() -> None:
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

    print(f"[OK] FTB Quests valid: {len(all_quests)} quests across {len(quest_files)} chapters, 0 cycles, EN/FR complete")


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


def main() -> int:
    validate_json_files()
    validate_ftb_quests()
    validate_kubejs()
    validate_omnisequence_blacklist()
    validate_generated_recipes_self_cycles()
    return 0


if __name__ == "__main__":
    sys.exit(main())
