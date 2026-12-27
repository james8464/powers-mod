"""Cross-check the offline lookup against the original CSV using the standard library."""

import csv
import json
import unittest

from build_interaction_reference import MARKER, PAGE, ROOT, RULE_FIELDS, build, catalogue, render


class ReferenceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.page = PAGE.read_text(encoding="utf-8")
        cls.data = json.loads(cls.page.split(MARKER)[1].split("</script>")[0])
        cls.actions = catalogue((ROOT / "action-catalogue.md").read_text(encoding="utf-8"))
        with (ROOT / "interaction-matrix.csv").open(newline="", encoding="utf-8") as stream:
            cls.rows = list(csv.DictReader(stream))

    def test_all_rows_match_the_original(self):
        data = self.data
        names = [row["id"] for row in data["actions"]]
        self.assertEqual(names, sorted(self.actions))
        self.assertEqual(sum(map(len, data["pairs"])), len(self.rows))
        for row in self.rows:
            i, j = names.index(row["first"]), names.index(row["second"])
            rule = data["rules"][data["pairs"][i][j - i]]
            self.assertEqual(rule, {key: row[key] for key in RULE_FIELDS})

    def test_page_is_up_to_date(self):
        self.assertEqual(render(self.page, build(self.actions, self.rows)), self.page)

    def test_missing_duplicate_and_mislabelled_pairs_are_rejected(self):
        with self.assertRaisesRegex(ValueError, "Missing pair"):
            build(self.actions, self.rows[:-1])
        with self.assertRaisesRegex(ValueError, "duplicate pair"):
            build(self.actions, [self.rows[0], self.rows[0]])
        with self.assertRaisesRegex(ValueError, "Origin mismatch"):
            build(self.actions, [{**self.rows[0], "second_origin": "UNKNOWN"}])

    def test_html_in_catalogue_text_cannot_end_the_data_block(self):
        text = "</script><b>"
        updated = render(self.page, {"value": text})
        payload = updated.split(MARKER)[1].split("</script>")[0]
        self.assertNotIn("<", payload)
        self.assertEqual(json.loads(payload)["value"], text)


if __name__ == "__main__":
    unittest.main()
