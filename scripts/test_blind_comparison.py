import contextlib
import io
import json
import random
import re
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import blind_comparison
from benchmark_results import read_run, read_template
from test_benchmark_results import RECIPE, write_result_file

OTHER_RECIPE = {**RECIPE, "name": "Tide Lantern", "title": "Harbor Lights", "subtitle": "Slow Water", "bg": "#102A43"}


def run_script(*arguments):
    output = io.StringIO()
    command = ["blind_comparison.py", *(str(argument) for argument in arguments)]
    with mock.patch("sys.argv", command), contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
        return blind_comparison.main(), output.getvalue()


class ComparisonTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = folder.name
        self.first = write_result_file(self.folder)

    def pairs(self, second_reply=json.dumps(OTHER_RECIPE)):
        second = write_result_file(self.folder, reply=second_reply, model_file="large.model")
        runs = [read_run(self.first), read_run(second)]
        return blind_comparison.make_pairs(runs, blind_comparison.read_requests(), random.Random(1))

    def page(self, **options):
        return blind_comparison.page_html(self.pairs(**options), read_template())


class PageTest(ComparisonTest):
    def test_the_page_holds_ten_pairs_with_the_themes_of_the_requests_in_order(self):
        headings = re.findall(r"<h2>\d+\. (.+)</h2>", self.page())
        self.assertEqual([request.theme for request in blind_comparison.read_requests()], headings)
        self.assertEqual(10, len(headings))

    def test_each_pair_holds_the_texts_and_colors_of_both_recipes(self):
        pairs = self.page().split('<section class="pair">')[1:]
        for pair in pairs:
            for recipe in (RECIPE, OTHER_RECIPE):
                for key in ("name", "title", "subtitle"):
                    self.assertIn(f"<dd>{recipe[key]}</dd>", pair)
                for key in read_template().colors:
                    swatch = f'<span class="swatch" style="background: {recipe[key]}"></span>{key} {recipe[key]}'
                    self.assertIn(swatch, pair)

    def test_the_page_names_no_model_and_no_result_file(self):
        page = self.page()
        for name in ("small.model", "large.model", self.folder):
            self.assertNotIn(name, page)

    def test_a_text_of_the_model_is_escaped(self):
        page = self.page(second_reply=json.dumps({**RECIPE, "title": "<script>x", "tags": ["<script>y"]}))
        self.assertIn("&lt;script&gt;x", page)
        self.assertNotIn("<script>x", page)
        self.assertNotIn("<script>y", page)

    def test_a_wrong_color_is_shown_as_text_and_is_in_no_style(self):
        page = self.page(second_reply=json.dumps({**RECIPE, "primary": "#A0522"}))
        self.assertIn('<span class="swatch"></span>primary #A0522<', page)
        self.assertFalse([style for style in re.findall(r'style="([^"]*)"', page) if re.search(r"#A0522\b", style)])

    def test_a_wrong_color_gives_the_card_the_default_of_the_template(self):
        style = blind_comparison.card_style({**RECIPE, "primary": "#A0522"}, read_template())
        self.assertIn(f"--primary: {read_template().colors['primary']}", style)

    def test_a_row_with_no_recipe_says_so(self):
        self.assertEqual(10, self.page(second_reply="Sorry, no.").count("No valid recipe"))


class KeyTest(ComparisonTest):
    def test_the_first_file_is_a_in_some_pairs_and_b_in_others(self):
        key = blind_comparison.make_key(self.pairs())
        self.assertEqual(set(key.models), {side["A"] for side in key.pairs.values()})

    def test_the_key_says_the_same_as_the_page(self):
        pairs = self.pairs()
        key = blind_comparison.make_key(pairs)
        names_on_page = re.findall(r"<dt>name</dt><dd>(.+?)</dd>", blind_comparison.page_html(pairs, read_template()))
        names = {"small.model": RECIPE["name"], "large.model": OTHER_RECIPE["name"]}
        files = [side[letter] for side in key.pairs.values() for letter in ("A", "B")]
        self.assertEqual([names[key.models[file]] for file in files], names_on_page)


class PageCommandTest(ComparisonTest):
    def test_the_page_and_the_key_are_written(self):
        out = Path(self.folder) / "out"
        exit_code, _ = run_script("page", "--first", self.first, "--second", self.first, "--out", out)
        self.assertEqual(0, exit_code)
        self.assertEqual(["comparison-key.json", "comparison.html"], sorted(file.name for file in out.iterdir()))

    def test_a_run_with_fewer_rows_than_requests_gives_2(self):
        saved_run = json.loads(self.first.read_text())
        shorter = Path(self.folder) / "shorter.json"
        shorter.write_text(json.dumps({**saved_run, "rows": saved_run["rows"][:9]}))
        exit_code, _ = run_script("page", "--first", self.first, "--second", shorter, "--out", self.folder)
        self.assertEqual(2, exit_code)


class CountCommandTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.key_file = Path(folder.name) / "comparison-key.json"
        odd, even = {"A": "run-1.json", "B": "run-2.json"}, {"A": "run-2.json", "B": "run-1.json"}
        self.key_file.write_text(json.dumps({
            "models": {"run-1.json": "small.model", "run-2.json": "large.model"},
            "pairs": {str(number): odd if number % 2 else even for number in range(1, 11)},
        }))

    def test_each_result_file_gets_its_model_and_its_picks(self):
        result = run_script("count", "--key", self.key_file, "--picks", "1A 2A 3B 4A 5B 6A 7B 8B 9A 10A")
        lines = "run-1.json model=small.model picked=3/10\nrun-2.json model=large.model picked=7/10\n"
        self.assertEqual((0, lines), result)

    def test_a_wrong_line_of_picks_gives_2(self):
        nine_picks = "1A 2A 3A 4A 5A 6A 7A 8A 9A"
        for picks in (nine_picks, f"{nine_picks} 9B", f"{nine_picks} 10A 10B", f"{nine_picks} 10C"):
            with self.subTest(picks=picks):
                exit_code, message = run_script("count", "--key", self.key_file, "--picks", picks)
                self.assertEqual(2, exit_code)
                self.assertIn("one pick, A or B, for each of the 10 requests", message)

    def test_a_missing_key_gives_2(self):
        exit_code, _ = run_script("count", "--key", self.key_file.with_name("missing.json"), "--picks", "1A")
        self.assertEqual(2, exit_code)
