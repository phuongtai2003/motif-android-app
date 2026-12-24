import contextlib
import io
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import check_runs
from benchmark_results import Row, Run
from test_benchmark_results import RECIPE, write_result_file


def sample_run(backend="GPU", valid=10, slowest_millis=14999, repairs=0, recipe=RECIPE):
    rows = [Row(number, 4000, number <= valid, False, 0, 20.5, "", RECIPE) for number in range(1, 11)]
    rows[2] = Row(3, slowest_millis, True, False, repairs, 20.5, "", recipe)
    return Run("run-1.json", "small.model", backend, False, 4562, rows)


class SpeedTest(unittest.TestCase):
    def test_eight_valid_recipes_under_the_limit_on_the_gpu_pass(self):
        run = sample_run(valid=8)
        self.assertEqual([], check_runs.speed_problems(run))

    def test_a_run_on_the_cpu_fails(self):
        run = sample_run(backend="CPU")
        self.assertEqual(["run-1.json: the backend is CPU, not GPU"], check_runs.speed_problems(run))

    def test_seven_valid_recipes_fail(self):
        run = sample_run(valid=7)
        self.assertEqual(["run-1.json: 7 valid recipes, at least 8 are needed"], check_runs.speed_problems(run))

    def test_a_recipe_of_15000_ms_fails(self):
        run = sample_run(slowest_millis=15000)
        self.assertEqual(
            ["run-1.json, request 3: took 15000 ms, the limit is under 15000 ms"], check_runs.speed_problems(run)
        )


class TextTest(unittest.TestCase):
    def test_a_color_of_five_digits_fails_and_is_named(self):
        run = sample_run(recipe={**RECIPE, "primary": "#A0522"})
        self.assertEqual(
            ['run-1.json, request 3: primary is "#A0522", not #RRGGBB'],
            check_runs.text_problems(run, ["bg", "primary"]),
        )

    def test_a_missing_color_fails_and_is_named(self):
        run = sample_run(recipe={key: value for key, value in RECIPE.items() if key != "primary"})
        self.assertEqual(
            ["run-1.json, request 3: primary is null, not #RRGGBB"], check_runs.text_problems(run, ["bg", "primary"])
        )

    def test_two_repairs_pass(self):
        run = sample_run(repairs=2)
        self.assertEqual([], check_runs.text_problems(run, ["bg"]))

    def test_three_repairs_fail(self):
        run = sample_run(repairs=3)
        self.assertEqual(["run-1.json: 3 repairs, at most 2 are allowed"], check_runs.text_problems(run, ["bg"]))


class ExitCodeTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = folder.name

    def exit_code(self, *files):
        arguments = ["check_runs.py", *(str(file) for file in files)]
        output = io.StringIO()
        with mock.patch("sys.argv", arguments), contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
            return check_runs.main()

    def test_all_runs_pass_gives_0(self):
        passing = write_result_file(self.folder)
        self.assertEqual(0, self.exit_code(passing, passing))

    def test_one_failed_run_gives_1(self):
        passing, failing = write_result_file(self.folder), write_result_file(self.folder, backend="CPU")
        self.assertEqual(1, self.exit_code(passing, failing))

    def test_a_missing_file_gives_2(self):
        missing = Path(self.folder) / "missing.json"
        self.assertEqual(2, self.exit_code(missing))

    def test_a_file_that_is_no_result_file_gives_2(self):
        for content in ("not JSON", "[]", '{"rows": []}'):
            with self.subTest(content=content):
                other = Path(self.folder) / "other.json"
                other.write_text(content)
                self.assertEqual(2, self.exit_code(other))
