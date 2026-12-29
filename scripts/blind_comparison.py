import argparse
import html
import json
import random
import re
import sys
from collections import Counter
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Dict

from benchmark_results import REPOSITORY, CannotRun, Run, is_color, read_run, read_template

REQUESTS_FILE = (
    REPOSITORY / "domain/generation/src/commonMain/kotlin/dev/taiphuong/motif/domain/generation/model/BenchmarkCases.kt"
)
REQUEST_PATTERN = r'"([^"]+)" to \("([^"]+)" to "([^"]+)"\)'
PAGE_FILE = Path(__file__).with_name("blind_comparison.html")
PAIRS_PLACE = "{{pairs}}"
LETTERS = ("A", "B")


@dataclass
class Request:
    theme: str
    style: str
    colors: str


@dataclass
class Pair:
    number: int
    request: Request
    runs: Dict[str, Run]


@dataclass
class Key:
    models: Dict[str, str]
    pairs: Dict[str, Dict[str, str]]


def read_requests():
    return [Request(*found) for found in re.findall(REQUEST_PATTERN, REQUESTS_FILE.read_text(encoding="utf-8"))]


def require_a_row_for_each_request(run, requests):
    if [row.number for row in run.rows] != list(range(1, len(requests) + 1)):
        raise CannotRun(
            f"{run.file} has {len(run.rows)} rows, but it needs the rows 1 to {len(requests)}, "
            f"one for each request found in {REQUESTS_FILE.name}"
        )


def make_pairs(runs, requests, chance):
    for run in runs:
        require_a_row_for_each_request(run, requests)
    return [
        Pair(number, request, dict(zip(LETTERS, chance.sample(runs, len(runs)))))
        for number, request in enumerate(requests, start=1)
    ]


def make_key(pairs):
    return Key(
        models={run.file: run.model_file for run in pairs[0].runs.values()},
        pairs={str(pair.number): {letter: run.file for letter, run in pair.runs.items()} for pair in pairs},
    )


def escaped(value):
    text = value if isinstance(value, str) else json.dumps(value, ensure_ascii=False)
    return html.escape(text)


def card_style(recipe, template):
    colors = {
        key: recipe[key] if is_color(recipe.get(key)) else default for key, default in template.colors.items()
    }
    return "; ".join(f"--{key}: {value}" for key, value in {**template.numbers, **colors}.items())


def preview_html(recipe, template):
    slots = "".join(f'<p class="{slot}">{escaped(recipe.get(slot))}</p>' for slot in template.slots)
    return (
        f'<div class="preview" style="{card_style(recipe, template)}"><div class="card"><div class="album"></div>'
        f'<div class="player"><div class="slots">{slots}</div><div class="play">▶&#xFE0E;</div></div></div></div>'
    )


def texts_html(recipe, slots):
    texts = "".join(f"<dt>{key}</dt><dd>{escaped(recipe.get(key))}</dd>" for key in ("name", *slots))
    return f"<dl>{texts}</dl>"


def tags_html(tags):
    tag_list = tags if isinstance(tags, list) else [tags]
    return f'<ul class="tags">{"".join(f"<li>{escaped(tag)}</li>" for tag in tag_list)}</ul>'


def swatch_html(key, value):
    style = f' style="background: {value}"' if is_color(value) else ""
    return f'<li><span class="swatch"{style}></span>{key} {escaped(value)}</li>'


def recipe_html(recipe, template):
    if recipe is None:
        return "<p>No valid recipe</p>"
    swatches = "".join(swatch_html(key, recipe.get(key)) for key in template.colors)
    return "\n".join([
        preview_html(recipe, template),
        texts_html(recipe, template.slots),
        tags_html(recipe.get("tags")),
        f"<ul>{swatches}</ul>",
    ])


def side_html(pair, letter, template):
    recipe = pair.runs[letter].rows[pair.number - 1].recipe
    pick = f"{pair.number}{letter}"
    return (
        f'<article class="side">\n<h3>{letter}</h3>\n{recipe_html(recipe, template)}\n'
        f'<button type="button" data-pick="{pick}" aria-pressed="false">{pick}</button>\n</article>'
    )


def pair_html(pair, template):
    request = pair.request
    sides = "\n".join(side_html(pair, letter, template) for letter in LETTERS)
    return (
        f'<section class="pair">\n<h2>{pair.number}. {escaped(request.theme)}</h2>\n'
        f"<p>Style: {escaped(request.style)}. Colors: {escaped(request.colors)}.</p>\n"
        f'<div class="sides">\n{sides}\n</div>\n</section>'
    )


def page_html(pairs, template):
    pairs_html = "\n".join(pair_html(pair, template) for pair in pairs)
    return PAGE_FILE.read_text(encoding="utf-8").replace(PAIRS_PLACE, pairs_html)


def write_page(options):
    runs = [read_run(options.first), read_run(options.second)]
    pairs = make_pairs(runs, read_requests(), random.Random())
    folder = Path(options.out)
    folder.mkdir(parents=True, exist_ok=True)
    page_file, key_file = folder / "comparison.html", folder / "comparison-key.json"
    page_file.write_text(page_html(pairs, read_template()), encoding="utf-8")
    key_file.write_text(json.dumps(asdict(make_key(pairs)), indent=2), encoding="utf-8")
    print(f"page: {page_file}\nkey, not to be opened before the picks are in: {key_file}")


def read_key(path):
    try:
        return Key(**json.loads(Path(path).read_text(encoding="utf-8")))
    except OSError as error:
        raise CannotRun(f"{path} can't be read: {error.strerror}")
    except (ValueError, TypeError):
        raise CannotRun(f"{path} is not a key of the comparison")


def read_picks(line, numbers):
    words = line.split()
    picks = {word[:-1]: word[-1] for word in words}
    if len(words) != len(numbers) or set(picks) != set(numbers) or not set(picks.values()) <= set(LETTERS):
        raise CannotRun(f"The line needs one pick, A or B, for each of the {len(numbers)} requests, like 1A 2B 3A")
    return picks


def count_picks(key, picks):
    counts = Counter(key.pairs[number][letter] for number, letter in picks.items())
    return {file: counts[file] for file in key.models}


def print_counts(options):
    key = read_key(options.key)
    counts = count_picks(key, read_picks(options.picks, key.pairs))
    for file, count in counts.items():
        print(f"{file} model={key.models[file]} picked={count}/{len(key.pairs)}")


def parse_options():
    parser = argparse.ArgumentParser(
        description="Compares the recipes of two benchmark runs without the names of their models.",
        epilog="Exit code 0: done. 2: could not run.",
    )
    commands = parser.add_subparsers(required=True, metavar="{page,count}")
    page = commands.add_parser("page", help="writes the page with the pairs, and its key")
    page.add_argument("--first", required=True, help="JSON file that the benchmark saved")
    page.add_argument("--second", required=True, help="JSON file of the other run")
    page.add_argument("--out", required=True, help="folder for comparison.html and comparison-key.json")
    page.set_defaults(run_command=write_page)
    count = commands.add_parser("count", help="counts the picks for each result file and its model")
    count.add_argument("--key", required=True, help="comparison-key.json that page wrote")
    count.add_argument("--picks", required=True, help='one pick for each request, for example "1A 2B 3A ..."')
    count.set_defaults(run_command=print_counts)
    return parser.parse_args()


def main():
    options = parse_options()
    try:
        options.run_command(options)
    except CannotRun as problem:
        print(problem, file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
