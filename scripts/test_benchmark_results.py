import json
import tempfile
import unittest
from pathlib import Path

from benchmark_results import is_color, read_run, read_template

RECIPE = {
    "name": "Dusk Mariner",
    "title": "Oceanic Player",
    "subtitle": "Evening Tide Audio",
    "bg": "#0A192F",
    "surface": "#1E3A8A",
    "primary": "#3B82F6",
    "accent": "#F472B6",
    "text": "#F0F9FF",
    "tags": ["ocean", "dusk"],
}


def saved_row(number, reply):
    return {
        "number": number,
        "millis": 4000,
        "valid": True,
        "usedRetry": False,
        "repairs": 0,
        "reply": reply,
        "tokensPerSecond": 20.5,
    }


def write_result_file(folder, reply=json.dumps(RECIPE), backend="GPU", model_file="small.model"):
    path = Path(folder) / f"{model_file}-{backend}.json"
    path.write_text(json.dumps({
        "modelFile": {"name": model_file},
        "backend": backend,
        "settings": {"multiTokenPrediction": False},
        "loadMillis": 4562,
        "rows": [saved_row(number, reply) for number in range(1, 11)],
    }))
    return path


class ReadRunTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = folder.name

    def test_a_result_file_gives_its_model_backend_load_time_and_rows(self):
        path = write_result_file(self.folder)
        run = read_run(path)
        self.assertEqual(("small.model", "GPU", 4562), (run.model_file, run.backend, run.load_millis))
        self.assertEqual(list(range(1, 11)), [row.number for row in run.rows])

    def test_a_reply_in_a_code_block_is_read(self):
        path = write_result_file(self.folder, reply=f"```json\n{json.dumps(RECIPE, indent=2)}\n```")
        run = read_run(path)
        self.assertEqual(RECIPE, run.rows[0].recipe)

    def test_a_reply_that_is_not_json_gives_no_recipe(self):
        for reply in ("Sorry, no.", '{"name": "Dusk"', "{name}"):
            with self.subTest(reply=reply):
                run = read_run(write_result_file(self.folder, reply=reply))
                self.assertIsNone(run.rows[0].recipe)


class ReadTemplateTest(unittest.TestCase):
    def test_the_real_template_gives_its_slots_and_colors(self):
        template = read_template()
        self.assertEqual(["title", "subtitle"], template.slots)
        self.assertEqual(["bg", "surface", "primary", "accent", "text"], list(template.colors))


class IsColorTest(unittest.TestCase):
    def test_six_digits_in_upper_or_lower_case_are_a_color(self):
        for value in ("#0A192F", "#0a192f"):
            with self.subTest(value=value):
                self.assertTrue(is_color(value))

    def test_another_length_a_missing_sign_or_a_wrong_letter_is_no_color(self):
        for value in ("#0A192", "#0A192FF", "0A192F", "#0A19ZF"):
            with self.subTest(value=value):
                self.assertFalse(is_color(value))
