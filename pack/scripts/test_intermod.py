"""Small synthetic packs. No Minecraft install or network required."""
import json
from pathlib import Path
import tempfile
import unittest
from zipfile import ZipFile

from intermod import Catalog, Rule, analyze, parse, solve


def result(rules, item, tier=0, sources=None, floors=None, restricted=()):
    goals = [{"tier": tier, "item": item}]
    return analyze(rules, goals, sources or {}, floors or {}, set(restricted))[0][0]


class ProgressionTests(unittest.TestCase):
    def test_intermod_cycle_reaches_quest(self):
        rules = [
            Rule("er:core", [["other:plate"]], {"er:core"}),
            Rule("other:press", [["er:core"]], {"other:plate"}),
            Rule("third:rocket", [["er:core"]], {"third:rocket"}),
        ]
        for tier in range(13):
            r = result(rules, "third:rocket", tier)
            self.assertEqual(r["status"], "blocked")
            self.assertEqual(r["path"][-1]["reason"], "cycle")
            self.assertEqual(r["path"][1]["recipe"], "er:core")
        rules.append(Rule("seed", [["sky:dust"]], {"other:plate"}))
        self.assertEqual(result(rules, "third:rocket")["status"], "unknown")
        self.assertEqual(result(rules, "third:rocket", sources={"sky:dust": 0})["status"], "reachable")

    def test_alternatives_and_tier(self):
        rules = [Rule("a:mix", [["b:rare", "c:common"], ["a:water"]], {"a:out"})]
        sources = {"b:rare": 12, "c:common": 1, "a:water": 2}
        floors = {"c:common": 3}
        late = result(rules, "a:out", 2, sources, floors)
        self.assertEqual((late["status"], late["earliest_possible"]), ("late", 3))
        self.assertEqual(late["path"][-1]["item"], "c:common")
        self.assertEqual(result(rules, "a:out", 3, sources, floors)["status"], "reachable")

    def test_restricted_and_unmodelled(self):
        self.assertEqual(result([], "loot:gift")["status"], "unknown")
        self.assertEqual(result([], "loot:gift", restricted=["loot:gift"])["status"], "blocked")

    def test_recipe_unlock_is_not_the_same_as_item(self):
        rules = [Rule("other:a", [["other:b"]], {"other:a"}), Rule("other:b", [["other:a"]], {"other:b"})]
        self.assertEqual(solve(rules, {}, {})[0], {})
        self.assertEqual(solve(rules, {"other:a": 5}, {})[0]["other:b"], 5)

    def test_jar_tags_conditions_unification_and_recovery(self):
        def craft(item, output):
            return {"type": "minecraft:crafting_shapeless", "ingredients": [item], "result": {"id": output}}

        with tempfile.TemporaryDirectory() as tmp:
            jar = Path(tmp) / "external.jar"
            with ZipFile(jar, "w") as z:
                def put(name, data):
                    z.writestr("data/" + name + ".json", json.dumps(data))
                put("c/tags/item/rods", {"values": ["#c:rods/iron"]})
                put("c/tags/item/rods/iron", {"values": ["a:rod"]})
                put("a/recipe/rod", craft("a:iron", "a:rod"))
                put("a/recipe/tank", craft("a:rod", "a:tank"))
                put("a/recipe/optional", {**craft("a:iron", "a:rod"),
                    "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "missing"}]})
            c = Catalog({"a"}, {}, {})
            c.jar(jar)
            ops = {"removed": [{"output": "b:tank"}], "replaceInputs": [],
                   "replaceOutputs": [{"filter": {"mod": "a"}, "from": "#c:rods", "to": "b:rod"}],
                   "added": [{"id": "b:tank", "type": "minecraft:crafting_shaped",
                              "inputs": ["a:tank"], "outputs": ["b:tank"]}]}
            c.apply(ops)
            self.assertEqual(c.lost["a:rod"][0]["replaced_by"], ["b:rod"])
            self.assertNotIn("a:optional", c.recipes)
            self.assertIn("b:tank", c.recipes)
            self.assertEqual(result(list(c.recipes.values()), "b:tank", restricted=c.lost)["status"], "blocked")
            c = Catalog({"a"}, {}, {})
            c.jar(jar)
            ops["replaceInputs"].append({"filter": {"id": "a:tank"}, "from": "a:rod", "to": "b:rod"})
            c.apply(ops)
            self.assertEqual(result(list(c.recipes.values()), "b:tank", sources={"a:iron": 0})["status"], "reachable")

    def test_separating_water_breaks_hydrogen_loop(self):
        separator = parse("mek:water", {"type": "mekanism:separating",
            "input": {"id": "minecraft:water"}, "left_chemical_output": {"id": "mek:h"},
            "right_chemical_output": {"id": "mek:o"}}, {}, {})
        rules = [Rule("mek:a", [["chemical:mek:h"]], {"chemical:mek:o"}),
                 Rule("mek:b", [["chemical:mek:o"]], {"chemical:mek:h"})]
        self.assertEqual(result(rules, "chemical:mek:o")["status"], "blocked")
        sources = {"fluid:minecraft:water": 0, "mekanism:electrolytic_separator": 3}
        self.assertEqual(result(rules + [separator], "chemical:mek:o", 3, sources)["status"], "reachable")

    def test_machine_and_tiered_table_cycle(self):
        table = "avaritia:sculk_crafting_table"
        recipe = parse("a:catalyst", {"type": "avaritia:shaped_table", "tier": 1,
            "key": {"A": {"item": "minecraft:sculk"}}, "result": {"id": "a:catalyst"}}, {}, {})
        rules = [recipe, Rule("a:table", [["a:catalyst"]], {table})]
        self.assertEqual(result(rules, table, 9)["status"], "blocked")

    def test_machine_grade_and_fluid_alternatives(self):
        rule = parse("er:processor", {"type": "er:process", "min_tier": 2,
            "inputs": [{"ingredient": [{"item": "a:x"}, {"item": "a:y"}]}],
            "fluid_input": {"id": "a:x"}, "outputs": [{"item": {"id": "er:processor"}}]},
            {"er:process": (["er:controller"], ["er:low", "er:high"])}, {"er:low": 1, "er:high": 2})
        self.assertEqual(rule.groups, [["a:x", "a:y"], ["fluid:a:x"], ["er:controller"], ["er:high"]])

    def test_unknown_condition_cannot_prove_access(self):
        c = Catalog(set(), {}, {})
        c.read("data/test/recipe/alt.json", json.dumps({"type": "minecraft:smelting",
            "neoforge:conditions": [{"type": "test:custom"}],
            "ingredient": "test:raw", "result": {"id": "test:bar"}}))
        self.assertEqual(result(list(c.recipes.values()), "test:bar", sources={"test:raw": 0})["status"], "unknown")


if __name__ == "__main__":
    unittest.main()
