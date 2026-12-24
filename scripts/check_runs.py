import argparse
import json
import statistics
import sys
from dataclasses import dataclass
from typing import List

from benchmark_results import CannotRun, Run, is_color, read_run, read_template

REQUIRED_BACKEND = "GPU"
REQUIRED_VALID_RECIPES = 8
RECIPE_LIMIT_MILLIS = 15000
ALLOWED_REPAIRS = 2


@dataclass
class Verdict:
    run: Run
    too_slow: List[str]
    wrong_text: List[str]

    @property
    def passed(self):
        return not self.too_slow and not self.wrong_text


def count_valid(run):
    return sum(row.valid for row in run.rows)


def count_repairs(run):
    return sum(row.repairs for row in run.rows)


def speed_problems(run):
    problems = []
    if run.backend != REQUIRED_BACKEND:
        problems.append(f"{run.file}: the backend is {run.backend}, not {REQUIRED_BACKEND}")
    if count_valid(run) < REQUIRED_VALID_RECIPES:
        problems.append(f"{run.file}: {count_valid(run)} valid recipes, at least {REQUIRED_VALID_RECIPES} are needed")
    slow_rows = [row for row in run.rows if row.millis >= RECIPE_LIMIT_MILLIS]
    return problems + [
        f"{run.file}, request {row.number}: took {row.millis} ms, the limit is under {RECIPE_LIMIT_MILLIS} ms"
        for row in slow_rows
    ]


def color_problems(run, color_keys):
    return [
        f"{run.file}, request {row.number}: {key} is {as_json(row.recipe.get(key))}, not #RRGGBB"
        for row in run.rows
        if row.recipe is not None
        for key in color_keys
        if not is_color(row.recipe.get(key))
    ]


def text_problems(run, color_keys):
    problems = color_problems(run, color_keys)
    if count_repairs(run) > ALLOWED_REPAIRS:
        problems.append(f"{run.file}: {count_repairs(run)} repairs, at most {ALLOWED_REPAIRS} are allowed")
    return problems


def as_json(value):
    return json.dumps(value, ensure_ascii=False)


def median_speed(run):
    speeds = [row.tokens_per_second for row in run.rows if row.tokens_per_second is not None]
    return f"{statistics.median(speeds):.1f}" if speeds else "unknown"


def summary_line(run):
    times = [row.millis for row in run.rows]
    return " ".join([
        f"model={run.model_file}",
        f"backend={run.backend}",
        f"multi_token_prediction={'on' if run.multi_token_prediction else 'off'}",
        f"load={run.load_millis}ms",
        f"valid={count_valid(run)}/{len(run.rows)}",
        f"retries={sum(row.used_retry for row in run.rows)}",
        f"slowest={max(times)}ms",
        f"median={int(statistics.median(times))}ms",
        f"median_tokens_per_second={median_speed(run)}",
        f"repairs={count_repairs(run)}",
    ])


def recipe_line(row, slots):
    if row.recipe is None:
        return f"{row.number}. not JSON: {row.reply}"
    texts = [f"{key}={as_json(row.recipe.get(key))}" for key in ("name", *slots, "tags")]
    return f"{row.number}. {' '.join(texts)}"


def check(run, template):
    return Verdict(run, speed_problems(run), text_problems(run, template.colors))


def pass_or_fail(problems):
    return "FAIL" if problems else "PASS"


def print_verdict(verdict, slots):
    print(verdict.run.file)
    print(summary_line(verdict.run))
    for problem in verdict.too_slow + verdict.wrong_text:
        print(f"problem: {problem}")
    for row in verdict.run.rows:
        print(recipe_line(row, slots))
    print(f"speed: {pass_or_fail(verdict.too_slow)}")
    print(f"text: {pass_or_fail(verdict.wrong_text)}\n")


def parse_options():
    parser = argparse.ArgumentParser(
        description="Checks the speed and the text of saved runs of the model benchmark.",
        epilog="Exit code 0: every run passes speed and text. 1: a run fails. 2: could not run. "
        f"Speed: on the {REQUIRED_BACKEND}, at least {REQUIRED_VALID_RECIPES} valid recipes, each under "
        f"{RECIPE_LIMIT_MILLIS} ms. Text: every color is #RRGGBB, at most {ALLOWED_REPAIRS} repairs. "
        "Read the names and texts yourself: the script can't see a garbled word.",
    )
    parser.add_argument("files", nargs="+", metavar="result_file", help="JSON file that the benchmark saved")
    return parser.parse_args()


def main():
    options = parse_options()
    try:
        template = read_template()
        verdicts = [check(read_run(file), template) for file in options.files]
    except CannotRun as problem:
        print(problem, file=sys.stderr)
        return 2
    for verdict in verdicts:
        print_verdict(verdict, template.slots)
    return 0 if all(verdict.passed for verdict in verdicts) else 1


if __name__ == "__main__":
    sys.exit(main())
