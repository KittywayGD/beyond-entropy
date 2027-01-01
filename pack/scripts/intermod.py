"""Offline intermod reachability. No Minecraft classes or JAR code are executed."""
from collections import Counter, defaultdict, deque
from dataclasses import dataclass
import json
from pathlib import Path
import re
from zipfile import ZipFile

NEVER = 99
DATA = re.compile(r"data/([a-z0-9_.-]+)/(recipes?|tags/(?:items?|fluids?|(?:mekanism/)?chemical))/(.+)\.json")
MACHINES = {
    "mekanism:centrifuging": "mekanism:isotopic_centrifuge",
    "mekanism:dissolution": "mekanism:chemical_dissolution_chamber",
    "mekanism:separating": "mekanism:electrolytic_separator",
    "mekanism:oxidizing": "mekanism:chemical_oxidizer",
    "mekanism:chemical_infusing": "mekanism:chemical_infuser",
    "botania:pure_daisy": "botania:pure_daisy",
    "botania:state_copying_pure_daisy": "botania:pure_daisy",
    "botania:petal_apothecary": "botania:apothecary_default",
    "mekanism:compressing": "mekanism:osmium_compressor",
    "mekanism:injecting": "mekanism:chemical_injection_chamber",
    "ae2:inscriber": "ae2:inscriber", "ae2:charger": "ae2:charger",
    "advanced_ae:reaction": "advanced_ae:reaction_chamber",
    "extendedae:crystal_assembler": "extendedae:crystal_assembler",
    "ad_astra:nasa_workbench": "ad_astra:nasa_workbench",
    "ad_astra:alloying": "ad_astra:etrionic_blast_furnace",
    "ad_astra:compressing": "ad_astra:compressor",
    "ad_astra:refining": "ad_astra:fuel_refinery",
    "ad_astra:cryo_freezing": "ad_astra:cryo_freezer",
    "ars_nouveau:enchanting_apparatus": "ars_nouveau:enchanting_apparatus",
    "ars_nouveau:imbuement": "ars_nouveau:imbuement_chamber",
    "botania:mana_infusion": "botania:mana_pool", "botania:terra_plate": "botania:terra_plate",
    "botania:runic_altar": "botania:runic_altar", "botania:elven_trade": "botania:alfheim_portal",
    "powah:energizing": "powah:energizing_orb",
    "draconicevolution:fusion_crafting": "draconicevolution:crafting_core",
    "mekanism:metallurgic_infusing": "mekanism:metallurgic_infuser",
    "mekanism:enriching": "mekanism:enrichment_chamber", "mekanism:crushing": "mekanism:crusher",
    "mekanism:reaction": "mekanism:pressurized_reaction_chamber",
    "mekanism:nucleosynthesizing": "mekanism:antiprotonic_nucleosynthesizer",
    "mekanism:crystallizing": "mekanism:chemical_crystallizer",
    "molecularmanipulator:matter_fabrication": "molecularmanipulator:matter_fabrication_controller",
    "productivebees:centrifuge": "productivebees:centrifuge",
}
TABLES = ("sculk", "nether", "end", "extreme")
SIMPLE = {"minecraft:" + name for name in (
    "crafting_shaped", "crafting_shapeless", "smelting", "blasting", "smoking",
    "campfire_cooking", "smithing_transform", "stonecutting"
)} | {"mekanism:mek_data", "mekanism:chemical_conversion", "ae2:transform", "avaritia:shaped_table", "avaritia:shapeless_table",
     "cobblegengalore:blockgen"}


@dataclass
class Rule:
    rid: str
    groups: list[list[str]]  # AND of OR groups
    outputs: set[str]
    kind: str = ""
    tier: int = 0


def tokens(x, prefix=""):
    if isinstance(x, list):
        return [v for a in x for v in tokens(a, prefix)]
    if isinstance(x, dict):
        if x.get("type") == "neoforge:difference":
            return ["difference:" + json.dumps(x, sort_keys=True)]
        components = x.get("components", {})
        if isinstance(components, dict):
            bee = components.get("productivebees:bee_type")
            if bee and x.get("items") in ("productivebees:configurable_honeycomb", "productivebees:configurable_comb"):
                return ["comb:" + bee]
            entity = components.get("minecraft:entity_data", {})
            if isinstance(entity, dict) and entity.get("id") == "productivebees:configurable_bee" and entity.get("type"):
                return ["bee:" + entity["type"]]
        if isinstance(x.get("tag"), str):
            return tokens("#" + x["tag"].lstrip("#"), prefix)
        for key in ("ingredient", "item", "items", "values", "id", "fluid", "chemical", "Name", "block", "name"):
            if key in x:
                return tokens(x[key], prefix)
        return []
    if not isinstance(x, str) or not re.fullmatch(r"#?[a-z0-9_.:/-]+", x):
        return []
    name = x.lstrip("#")
    return [("#" if x.startswith("#") else "") + prefix + (name if ":" in name else "minecraft:" + name)]


def parse(rid, data, machines, grades):
    kind = data.get("type", "")
    if kind in {"productivebees:bee_conversion", "productivebees:bee_breeding", "productivebees:bee_spawning"}:
        parents = [tokens(data[k], "bee:") for k in ("parent1", "parent2", "source") if k in data]
        parents.extend(tokens(data[k]) for k in ("ingredient", "item", "spawn_item") if k in data)
        bees = tokens(data.get("results", data.get("offspring", data.get("result"))), "bee:")
        if parents and all(parents) and bees:
            return Rule(rid, parents, set(bees), kind)
        return None
    if kind not in SIMPLE and kind not in MACHINES and kind not in machines:
        return None
    groups, outputs = [], set()

    def require(value, prefix=""):
        groups.append(tokens(value, prefix) or ["?ingredient:" + rid])

    for key in ("inputs", "ingredients", "pedestalItems", "input_items", "catalysts", "ae_inputs"):
        values = data.get(key, [])
        if isinstance(values, dict):
            values = values.values() if kind == "ae2:inscriber" else [values]
        for x in values:
            require(x)
    for x in data.get("key", {}).values():
        require(x)
    for key in ("item_input", "ingredient", "input", "catalyst", "reagent", "base", "addition",
                "template", "modifier", "left", "right", "left_input", "right_input", "chemical_input", "input_fluid",
                "fluid_input", "fluid_inputs"):
        if not data.get(key):
            continue
        prefix = ""
        if "fluid" in key or (kind in {"ad_astra:refining", "mekanism:separating"} and key == "input"):
            prefix = "fluid:"
        elif kind == "mekanism:chemical_infusing" or key == "chemical_input" or (kind in {"mekanism:crystallizing", "mekanism:centrifuging"} and key == "input"):
            prefix = "chemical:"
        for x in data[key] if key == "fluid_inputs" else [data[key]]:
            require(x, prefix)
    for key in ("result", "results", "output", "outputs", "item_output", "item_outputs",
                "fluid_output", "fluid_outputs", "chemical_output", "left_chemical_output", "right_chemical_output"):
        prefix = ""
        if key.startswith("fluid") or kind in {"ad_astra:refining", "ad_astra:cryo_freezing"}:
            prefix = "fluid:"
        elif key.endswith("chemical_output") or kind in {"mekanism:dissolution", "mekanism:centrifuging", "mekanism:chemical_conversion", "mekanism:oxidizing", "mekanism:chemical_infusing"}:
            prefix = "chemical:"
        value = data.get(key)
        if isinstance(value, dict) and value.get("#t") == "ae2:f":
            prefix = "fluid:"
        outputs.update(tokens(value, prefix))
    if not outputs or not groups:
        return None
    if kind == "productivebees:centrifuge":
        if any(x.startswith("comb:") for group in groups for x in group):
            groups.append(["productivebees:advanced_oak_beehive"])
        groups = [[x.replace("comb:", "bee:") if x.startswith("comb:") else x for x in group]
                  for group in groups]
    if kind == "ars_nouveau:imbuement" and data.get("source", 0):
        groups.append(["ars_nouveau:source_jar"])
    if kind in machines:
        blocks, casings = machines[kind]
        groups.extend([b] for b in blocks)
        if casings:
            groups.append([c for c in casings if grades.get(c, 0) >= data.get("min_tier", 0)])
    if kind in MACHINES:
        groups.append([MACHINES[kind]])
    if kind in {"avaritia:shaped_table", "avaritia:shapeless_table"}:
        level = int(data.get("tier", 1))
        if not 1 <= level <= 4:
            return None
        groups.append([f"avaritia:{TABLES[level - 1]}_crafting_table"])
    return Rule(rid, groups, outputs, kind)


def condition(c, mods):
    """Three-valued NeoForge conditions. Unknowns must remain visible in the report."""
    op = c.get("type", "").split(":")[-1]
    if op == "mod_loaded":
        return c.get("modid") in mods
    if op == "not":
        value = condition(c["value"], mods)
        return None if value is None else not value
    if op in ("and", "or"):
        values = [condition(x, mods) for x in c["values"]]
        decisive = op == "or"
        if decisive in values:
            return decisive
        return None if None in values else not decisive
    return None


class Catalog:
    def __init__(self, mods, machines, grades):
        self.mods, self.machines, self.grades = mods, machines, grades
        self.tags = defaultdict(set)
        self.recipes = {}
        self.skipped = Counter()
        self.conditional = set()
        self.lost = defaultdict(list)

    def read(self, path, raw):
        m = DATA.fullmatch(path)
        if not m:
            return
        ns, folder, name = m.groups()
        rid = ns + ":" + name
        try:
            d = json.loads(raw)
        except (UnicodeError, json.JSONDecodeError):
            self.skipped["invalid_json"] += 1
            return
        if not isinstance(d, dict):
            self.skipped["non_object"] += 1
            return
        status = condition({"type": "and", "values": d.get("neoforge:conditions", [])}, self.mods)
        if status is False:
            self.skipped["disabled"] += 1
            return
        if folder.startswith("tags/"):
            prefix = "fluid:" if "/fluid" in folder else "chemical:" if "/chemical" in folder else ""
            values = self.tags["#" + prefix + rid]
            if d.get("replace"):
                values.clear()
            for v in d.get("values", []):
                values.update(tokens(v, prefix))
            return
        self.recipes.pop(rid, None)
        rule = parse(rid, d, self.machines, self.grades)
        if not rule:
            self.skipped[d.get("type", "unknown")] += 1
            return
        if status is None:
            rule.groups.append(["?condition:" + rid])
            self.conditional.add(rid)
        self.recipes[rid] = rule

    def jar(self, path):
        with ZipFile(path) as archive:
            for name in archive.namelist():
                if DATA.fullmatch(name) and not name.startswith("data/entropic_research/"):
                    self.read(name, archive.read(name))

    def folder(self, root):
        for path in sorted(root.rglob("*.json")):
            name = path.relative_to(root.parent).as_posix()
            if DATA.fullmatch(name):
                self.read(name, path.read_bytes())

    def expand(self, token):
        if token.startswith("difference:"):
            data = json.loads(token.split(":", 1)[1])
            base, sub = (set().union(*(self.expand(t) for t in tokens(data[k])))
                         for k in ("base", "subtracted"))
            return base - sub
        if not token.startswith("#"):
            return {token}
        pending, seen, members = [token], set(), set()
        while pending:
            tag = pending.pop()
            if tag in seen:
                continue
            seen.add(tag)
            for x in self.tags.get(tag, ()):
                if x.startswith("#"):
                    pending.append(x)
                else:
                    members.add(x)
        return members or {token}

    def matches(self, r, flt):
        if not isinstance(flt, dict) or set(flt) - {"id", "mod", "type", "output", "not"}:
            return False
        for key, value in flt.items():
            if key == "not":
                if any(self.matches(r, x) for x in (value if isinstance(value, list) else [value])):
                    return False
            elif key == "output":
                if not (r.outputs & self.expand(value)):
                    return False
            elif value != {"id": r.rid, "mod": r.rid.split(":")[0], "type": r.kind}[key]:
                return False
        return True

    def apply(self, kjs):
        # KubeJS filters only see original recipes, never additions in the same event.
        originals = {rid: set(r.outputs) for rid, r in self.recipes.items()}
        for f in kjs["removed"]:
            if set(f) == {"id"}:
                self.recipes.pop(f["id"], None)
            else:
                self.recipes = {k: r for k, r in self.recipes.items() if not self.matches(r, f)}
        for action in ("replaceInputs", "replaceOutputs"):
            for rep in kjs[action]:
                f, src, dst = rep["filter"], rep["from"], rep["to"]
                candidates = [self.recipes.get(f["id"])] if "id" in f else self.recipes.values()
                for r in candidates:
                    if not r:
                        continue
                    if action == "replaceOutputs":
                        found = self.expand(src) & r.outputs
                        if found and self.matches(r, f):
                            r.outputs = (r.outputs - found) | {dst}
                    elif self.matches(r, f):
                        r.groups = [[dst if x == src else x for x in g] for g in r.groups]
        for rid, before in originals.items():
            after = self.recipes[rid].outputs if rid in self.recipes else set()
            for item in sorted(before - after):
                self.lost[item].append({"recipe": rid, "replaced_by": sorted(after - before)})
        for row in kjs["added"]:
            rid = row["id"]
            if "raw" in row:
                rule = parse(rid, row["raw"], self.machines, self.grades)
            else:
                rule = Rule(rid, [[x] for x in row["inputs"]], set(row["outputs"]), row["type"])
            if rule:
                self.recipes[rid] = rule
            else:
                self.skipped[row["type"]] += 1
        for r in self.recipes.values():
            r.outputs = set().union(*(self.expand(t) for t in r.outputs))
            r.groups = [sorted(set().union(*(self.expand(t) for t in group))) for group in r.groups]


def solve(rules, sources, floors):
    """Least fixed point. Earliest tier = min(routes), max(requirements), min(alternatives)."""
    users = defaultdict(list)
    for i, recipe in enumerate(rules):
        for group in recipe.groups:
            for option in group:
                users[option].append(i)
    tiers = {x: max(t, floors.get(x, 0)) for x, t in sources.items()}
    via = {}
    queue = deque(range(len(rules)))
    while queue:
        rule = rules[queue.popleft()]
        tier = rule.tier
        for group in rule.groups:
            best = min((tiers.get(x, NEVER) for x in group), default=NEVER)
            if best == NEVER:
                break
            tier = max(tier, best)
        else:
            for out in sorted(rule.outputs):
                t = max(tier, floors.get(out, 0))
                if t < tiers.get(out, NEVER):
                    tiers[out] = t
                    via[out] = rule
                    queue.extend(users[out])
    return tiers, via


def analyze(rules, goals, sources, floors, restricted, lost=()):
    producers = defaultdict(list)
    inputs = set()
    for rule in rules:
        for output in sorted(rule.outputs):
            producers[output].append(rule)
        for group in rule.groups:
            inputs.update(group)
    targets = {g["item"] for g in goals}
    unknown = (inputs | targets) - producers.keys() - sources.keys() - restricted
    # Second pass gives unknown leaves the benefit of the doubt, never a cyclic product.
    known, _ = solve(rules, sources, floors)
    possible, via = solve(rules, {**dict.fromkeys(unknown, 0), **sources}, floors)

    # For long cascades, trace the shortest path to an output lost in KubeJS.
    # Only follow unsatisfied AND groups, never a failed alternative in a satisfied group.
    reverse = defaultdict(list)
    for r in rules:
        for group in r.groups:
            if not any(x in possible for x in group):
                for x in group:
                    reverse[x].extend((out, r.rid) for out in sorted(r.outputs) if out not in possible)
    queue = deque(sorted(lost))
    next_step = {}
    while queue:
        child = queue.popleft()
        for parent, rid in reverse[child]:
            if parent not in next_step:
                next_step[parent] = (child, rid)
                queue.append(parent)

    def witness(item, status, tier):
        path, seen = [], set()
        while item not in seen:
            seen.add(item)
            step = {"item": item}
            path.append(step)
            if status == "blocked":
                routes = producers.get(item, [])
                if not routes:
                    step["reason"] = "no_source"
                    break
                if item in next_step:
                    item, step["recipe"] = next_step[item]
                    step["alternatives"] = len(routes)
                    continue
                failures = []
                for r in routes:
                    missing = next(g for g in r.groups if not any(x in possible for x in g))
                    failures.append((r.rid, missing))
                step["alternatives"] = len(failures)
                rid, missing = min(failures, key=lambda pair: (item in pair[1], pair[0]))
                step["recipe"] = rid
                if not missing:
                    step["reason"] = "empty_group"
                    break
                item = missing[0]
            else:
                if item in unknown:
                    step["reason"] = "unknown_source"
                    break
                if item not in via or (status == "late" and floors.get(item, 0) == possible[item] > 0):
                    step["reason"] = "tier_floor"
                    break
                r = via[item]
                step["recipe"] = r.rid
                options = [min(g, key=lambda x: (possible.get(x, NEVER), known.get(x, NEVER), x))
                           for g in r.groups]
                if status == "unknown":
                    options = [x for x in options if known.get(x, NEVER) > tier]
                if not options or r.tier == possible[item] > 0 and status == "late":
                    step["reason"] = "recipe_tier"
                    break
                item = max(options, key=lambda x: possible[x])
        else:
            path.append({"item": item, "reason": "cycle"})
        return path

    results = []
    for goal in sorted(goals, key=lambda g: g["tier"]):
        item, tier = goal["item"], goal["tier"]
        if item not in possible:
            status = "blocked"
        elif possible[item] > tier:
            status = "late"
        elif known.get(item, NEVER) > tier:
            status = "unknown"
        else:
            status = "reachable"
        results.append({**goal, "status": status, "earliest_possible": possible.get(item),
                        "earliest_known": known.get(item),
                        "path": witness(item, status, tier) if status != "reachable" else []})
    return results, sorted(unknown)


def run(root, args, kjs, goals, machines, grades, buckets):
    directory = args.mods_dir or root / "pack/mods"
    prism = Path.home() / ".local/share/PrismLauncher"
    instance = prism / "instances/Beyond Entropy/minecraft/mods"
    if not args.mods_dir and not any(directory.glob("*.jar")) and instance.is_dir():
        directory = instance
    if directory == instance:
        libs = prism / "libraries"
        vanilla = libs / "com/mojang/minecraft/1.21.1/minecraft-1.21.1-client.jar"
        neo = libs / "net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar"
        if not args.vanilla_jar and vanilla.is_file():
            args.vanilla_jar = vanilla
        if not args.neoforge_jar and neo.is_file():
            args.neoforge_jar = neo
    jars = sorted(directory.glob("*.jar"))
    if args.mods_dir and not jars:
        raise ValueError(f"No JAR files in {directory}")
    if not jars:
        print("[WARN] Intermod check skipped. Supply --mods-dir with local JARs.")
        return not (args.strict_intermod or args.intermod_report)
    manifest = json.loads((root / "pack/manifest/modlist.json").read_text())
    lock = json.loads((root / "pack/manifest/cflock.json").read_text())
    actual = {f.name for f in jars}
    mismatches = sorted(f["filename"] for f in lock["files"] if f.get("required", True)
                        and not f.get("client_only") and f.get("filename") not in actual)
    if mismatches:
        print(f"[WARN] {len(mismatches)} server JAR filenames differ from cflock or are absent.")
    mods = {m["id"] for m in manifest["mods"]} | {"minecraft", "neoforge"}
    catalog = Catalog(mods, machines, grades)
    if args.vanilla_jar:
        catalog.jar(args.vanilla_jar)
    if args.neoforge_jar:
        catalog.jar(args.neoforge_jar)
    for jar in jars:
        if not jar.name.startswith("entropic_research-"):
            catalog.jar(jar)
    for folder in ("mod/src/generated/resources/data", "mod/src/main/resources/data", "pack/kubejs/data"):
        catalog.folder(root / folder)
    catalog.apply(kjs)
    config = json.loads(args.sources.read_text(encoding="utf-8"))
    rules = list(catalog.recipes.values())
    for name, row in config["routes"].items():
        rules.append(Rule("skyblock:" + name, [[v] if isinstance(v, str) else v for v in row["inputs"]],
                          set(row["outputs"]), tier=row.get("tier", 0)))
    for fluid, bucket in buckets.items():
        rules.append(Rule("fill:" + bucket, [[fluid], ["minecraft:bucket"]], {bucket}))
        rules.append(Rule("empty:" + bucket, [[bucket]], {fluid}))
    sources = {x: int(t) for t, values in config["sources"].items() for x in values}
    floors = {x: int(t) for t, values in config["floors"].items() for x in values}
    if not all(0 <= t <= 12 for t in [*sources.values(), *floors.values(), *(r.tier for r in rules)]):
        raise ValueError("Invalid Skyblock tier, expected 0..12")
    lost = set(catalog.lost) - sources.keys() - {x for r in rules for x in r.outputs}
    results, unknown = analyze(rules, goals, sources, floors, set(config["restricted"]) | lost, lost)
    for result in results:
        for step in result["path"]:
            if step["item"] in lost:
                step["reason"] = "lost_producer"
                step["changes"] = catalog.lost[step["item"]]
    summary = {f"T{t}": dict(Counter(g["status"] for g in results if g["tier"] == t))
               for t in range(13)}
    counts = Counter(g["status"] for g in results)
    print(f"[INTERMOD] {len(jars)} JARs in mods directory, {len(rules)} rules, "
          f"{len(results)} quest objectives: {dict(counts)}")
    if not args.neoforge_jar:
        print("[WARN] No NeoForge universal JAR. Common tags may be incomplete.")
    if not args.vanilla_jar:
        print("[WARN] No vanilla recipes loaded. Use --vanilla-jar PATH.")
    issues = [g for g in results if g["status"] in ("blocked", "late")]
    reasons = defaultdict(list)
    for goal in issues:
        reasons[goal["path"][-1]["item"]].append(goal)
    for cause, affected in list(reasons.items())[:8]:
        g = affected[0]
        trace = " -> ".join(s["item"] for s in g["path"])
        print(f"[WARN] T{g['tier']} {g['quest']} {g['status']} ({len(affected)} traces): {trace}")
        for change in g["path"][-1].get("changes", []):
            print(f"       {change['recipe']}: {cause} -> {change['replaced_by'] or 'removed'}")
    if issues or unknown:
        print("[INFO] Static model only. See --intermod-report for assumptions and detailed paths.")
    report = {"unmatched_cflock_files": mismatches, "jars": [p.name for p in jars], "vanilla": args.vanilla_jar.name if args.vanilla_jar else None,
              "neoforge": args.neoforge_jar.name if args.neoforge_jar else None,
              "profile": config, "rules": len(rules), "skipped": catalog.skipped, "conditional": sorted(catalog.conditional),
              "summary": summary, "unknown_inputs": unknown, "goals": results}
    if args.intermod_report:
        args.intermod_report.parent.mkdir(parents=True, exist_ok=True)
        args.intermod_report.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    return not args.strict_intermod or (bool(jars) and not issues)
