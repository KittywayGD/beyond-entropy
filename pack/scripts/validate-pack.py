#!/usr/bin/env python3
"""
Valide l'intégrité du modpack Beyond Entropy :
- Syntaxe JSON du manifeste et des fichiers de langue KubeJS
- Graphe des quêtes FTB Quests (0 cycle, 0 dépendance manquante, 0 ID dupliqué, 0 objet interdit, 0 collision de coordonnées)
- Couverture des traductions EN/FR pour toutes les quêtes
- Scripts KubeJS serveur (IDs uniques, 0 remove/replaceInput ciblant un ajout du même événement)
"""
import collections
import glob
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


def validate_kubejs() -> None:
    js_files = sorted((REPO_ROOT / "pack/kubejs/server_scripts").glob("*.js"))
    added_ids: list[tuple[str, str]] = []
    for jf in js_files:
        jtxt = jf.read_text(encoding="utf-8")
        for bad in FORBIDDEN_ITEMS:
            assert bad not in jtxt, f"Forbidden item {bad} in {jf.name}"
        for aid in re.findall(r"\.id\('([^']+)'\)", jtxt):
            added_ids.append((jf.name, aid))

    counts = collections.Counter(aid for _, aid in added_ids)
    dups = [k for k, v in counts.items() if v > 1]
    assert not dups, f"Duplicate KubeJS recipe IDs: {dups}"

    added_set = set(counts.keys())
    for jf in js_files:
        jtxt = jf.read_text(encoding="utf-8")
        for target_id in re.findall(r"(?:remove|replaceInput)\s*\(\s*\{\s*id:\s*'([^']+)'", jtxt):
            assert target_id not in added_set, f"{jf.name} targets same-event added recipe {target_id}"

    print(f"[OK] KubeJS server scripts valid: {len(added_ids)} unique added recipes across {len(js_files)} scripts")


def main() -> int:
    validate_json_files()
    validate_ftb_quests()
    validate_kubejs()
    return 0


if __name__ == "__main__":
    sys.exit(main())
