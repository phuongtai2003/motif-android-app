import json
import re
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Optional

REPOSITORY = Path(__file__).resolve().parent.parent
TEMPLATE_FILE = REPOSITORY / "data/design/src/main/assets/templates/music_card_03.json"


class CannotRun(Exception):
    pass


@dataclass
class Row:
    number: int
    millis: int
    valid: bool
    used_retry: bool
    repairs: int
    tokens_per_second: Optional[float]
    reply: str
    recipe: Optional[dict]


@dataclass
class Run:
    file: str
    model_file: str
    backend: str
    multi_token_prediction: bool
    load_millis: int
    rows: List[Row]


@dataclass
class Template:
    slots: List[str]
    colors: Dict[str, str]
    numbers: Dict[str, int]


def is_color(value):
    return isinstance(value, str) and re.fullmatch(r"#[0-9A-Fa-f]{6}", value) is not None


def read_recipe(reply):
    json_object = re.search(r"\{.*\}", reply, re.DOTALL)
    if not json_object:
        return None
    try:
        return json.loads(json_object.group())
    except json.JSONDecodeError:
        return None


def row_from(saved_row):
    return Row(
        number=saved_row["number"],
        millis=saved_row["millis"],
        valid=saved_row["valid"],
        used_retry=saved_row["usedRetry"],
        repairs=saved_row["repairs"],
        tokens_per_second=saved_row["tokensPerSecond"],
        reply=saved_row["reply"],
        recipe=read_recipe(saved_row["reply"]),
    )


def run_from(path, saved_run):
    return Run(
        file=str(path),
        model_file=saved_run["modelFile"]["name"],
        backend=saved_run["backend"],
        multi_token_prediction=saved_run["settings"]["multiTokenPrediction"],
        load_millis=saved_run["loadMillis"],
        rows=[row_from(saved_row) for saved_row in saved_run["rows"]],
    )


def read_run(path):
    try:
        run = run_from(path, json.loads(Path(path).read_text(encoding="utf-8")))
    except OSError as error:
        raise CannotRun(f"{path} can't be read: {error.strerror}")
    except (ValueError, KeyError, TypeError):
        raise CannotRun(f"{path} is not a result file of the benchmark")
    if not run.rows:
        raise CannotRun(f"{path} has no rows")
    return run


def read_template():
    manifest = json.loads(TEMPLATE_FILE.read_text(encoding="utf-8"))
    return Template(
        slots=list(manifest["slots"]),
        colors={key: value for key, value in manifest["tokens"].items() if str(value).startswith("#")},
        numbers={key: value for key, value in manifest["tokens"].items() if isinstance(value, int)},
    )
