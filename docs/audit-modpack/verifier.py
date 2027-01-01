"""Audit hors ligne du pack, depuis la racine du dépôt. Python 3.11+ et Node.js."""
import collections
import csv
import json
from pathlib import Path
import re
import runpy
import subprocess
import tomllib

p = Path("pack")
dest = Path(__file__).resolve().parent
def manifest(name):
    return json.loads((p / "manifest" / (name + ".json")).read_bytes())

m = manifest("modlock")
cf = manifest("cflock")["files"]
mods = manifest("modlist")["mods"]
aliases = {"papyrus-config-lib": "supermartijn642s-config-lib"}
available = {f["slug"] for f in m["modrinth_files"] + m["curseforge_manual"]}
absent = {x["id"] for x in mods if x.get("status") != "local"
          and aliases.get(x["slug"], x["slug"]) not in available}
print("Absents du verrou Modrinth et de sa liste manuelle", sorted(absent))
for f in p.rglob("*.toml"):
    tomllib.loads(f.read_text("utf8"))
for f in (p / "defaultconfigs").glob("*.toml"):
    assert f.read_bytes() == (p / "config" / f.name).read_bytes(), f

# Les deux plateformes emploient parfois des noms différents pour le même projet.
slugs = {"applied-energistics-2": "ae2", "applied-flux": "appflux",
         "bookshelf": "bookshelf-lib", "codechicken-lib-1-8": "codechicken-lib",
         "ferritecore": "ferrite-core", "me-requester": "merequester"}
automatic = {f["slug"]: f for f in m["modrinth_files"]}
manual = {f["slug"] for f in m["curseforge_manual"]}
with (dest / "distribution.csv").open("w", encoding="utf-8-sig", newline="") as fp:
    writer = csv.writer(fp, lineterminator="\n")
    writer.writerow(["Projet CF", "Fichier CF", "Projet ID", "Fichier ID", "Modrinth", "Serveur"])
    for f in sorted(cf, key=lambda x: x["slug"]):
        slug = slugs.get(f["slug"], f["slug"])
        row = automatic.get(slug)
        client = row["env"]["client"] if row else "manuel" if slug in manual else "absent"
        server = row["env"]["server"] if row else client
        writer.writerow([f["slug"], f["filename"], f["projectID"], f["fileID"], client, server])

# Analyse ciblée de l'indentation SNBT produite par ce dépôt.
qs = {}
for f in sorted((p / "config/ftbquests/quests/chapters").glob("*.snbt")):
    section = f.read_text("utf8").split("quests: [", 1)[1]
    for b in re.findall(r"^\t\t\{\n(.*?)^\t\t\}", section, re.M | re.S):
        qid = re.search(r'^\t\t\tid: "(.*?)"', b, re.M)[1]
        links = re.findall(r"dependencies: \[(.*?)\]", b, re.S)
        parents = re.findall(r'"([A-F0-9]{16})"', links[0]) if links else []
        tasks = b.split("tasks: [")[-1].split("\n\t\t\t]")[0]
        items = re.findall(r'id: "([\w:./-]+:[\w/.-]+)"', tasks)
        assert qid not in qs
        qs[qid] = (f.stem, parents, items, "optional: true" in b, tasks)


def ancestors(k):
    seen = set()
    todo = [k]
    while todo:
        n = todo.pop()
        if n not in seen:
            seen.add(n)
            todo.extend(qs[n][1])
    return seen


affected = {k for k, v in qs.items() if any(t.split(":")[0] in absent for t in v[2])}
heart = ancestors("2000000000000C07")

fr = (p / "config/ftbquests/quests/lang/fr_fr.snbt").read_text("utf8")
titles = dict(re.findall(r'quest\.([0-9A-F]{16})\.title: "(.*)"', fr))
with (dest / "quetes.csv").open("w", encoding="utf-8-sig", newline="") as fp:
    writer = csv.writer(fp, lineterminator="\n")
    writer.writerow(["Chapitre","ID","Titre FR","Optionnelle","Prérequis directs","Objets de tâche",
                     "Chemin du Cœur inclus","Impact du verrou Modrinth","Quêtes sources"])
    for qid, (chapter, parents, items, optional, task) in qs.items():
        blockers = ancestors(qid) & affected
        impact = "direct" if qid in affected else "indirect" if blockers else ""
        writer.writerow([chapter, qid, titles.get(qid,""), "oui" if optional else "non",
                         " ".join(parents), " ".join(items), "oui" if qid in heart else "non",
                         impact, " ".join(sorted(blockers))])
print("Quêtes, liens, chemin final, direct, total touché", len(qs), sum(len(x[1]) for x in qs.values()),
      len(heart), len(affected), sum(bool(ancestors(k) & affected) for k in qs))
for adv in set(re.findall(r'advancement: "(entropic_research:[^"]+)"', str(qs))):
    assert Path("mod/src/generated/resources/data/entropic_research/advancement", adv.split(":")[1]+".json").exists(), adv

# Comparaison des recettes déclarées avec les deux sélections de mods.
validator = Path("pack/scripts/validate-pack.py")
v = runpy.run_path(str(validator))
js = v["KUBEJS_EXTRACTOR_JS"].replace("kind: 'shaped',","kind: 'shaped', pattern, key,")
files = sorted(map(str, (p / "kubejs/server_scripts").glob("*.js")))
def extract(disabled):
    code = js.replace("isLoaded() { return true; }",
                      "isLoaded(id) { return !"+json.dumps(sorted(disabled))+".includes(id); }")
    result = json.loads(subprocess.check_output(["node","-e",code,json.dumps(files)]))
    rows = result["added"]
    assert len({r["id"] for r in rows}) == len(rows)
    for r in rows:
        a = r.get("raw", r)
        if "pattern" in a and "key" in a:
            assert len(set(map(len, a["pattern"]))) == 1, r["id"]
            assert set("".join(a["pattern"])) - {" "} == set(a["key"]), r["id"]
    return {r["id"]:r for r in rows}

full, reduced = extract([]), extract(absent)
print("Nombre d’ajouts simulés",len(full),len(reduced))
with (dest / "recettes.csv").open("w", encoding="utf-8-sig", newline="") as fp:
    writer = csv.writer(fp, lineterminator="\n")
    writer.writerow(["ID","Type","Effet des absences du verrou Modrinth"])
    for rid, row in sorted(full.items()):
        status = "absente" if rid not in reduced else "modifiée" if row != reduced[rid] else ""
        writer.writerow([rid,row["type"],status])

# Expérience distincte du validateur officiel. Aucun fichier source n’est modifié.
source = validator.read_text("utf8")
needle = "reachable_fluids: set[str] = set()"
assert source.count(needle) == 1
patched = source.replace(needle, 'reachable_fluids: set[str] = {"fluid:entropic_research:liquid_source"}')
namespace = {"__file__": str(validator.resolve()), "__name__": "probe"}
exec(compile(patched, str(validator), "exec"), namespace)
print("Simulation conditionnelle avec la Source accessible")
namespace["validate_recipe_reachability"]()
