import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree
from pathlib import Path

PACKAGE = "dev.taiphuong.motif"
DUMP_FILE = "/data/local/tmp/motif-ui.xml"
GESTURE_MILLIS = 2000
FEED_SWIPES = 5
REQUIRED_SCROLL_PERCENT = 25
FRAME_LIMIT_MILLIS = 32
REQUIRED_PERCENT = 90
MINIMUM_FRAMES = 30
ATTEMPTS = 8
WELCOME_BUTTON = "Skip"
LEAVE_BUTTONS = ("Not now", "Open Motif")


class CannotRun(Exception):
    pass


class Device:
    def __init__(self, serial):
        self.serial = serial

    def adb(self, *arguments):
        try:
            result = subprocess.run(["adb", "-s", self.serial, *arguments], capture_output=True, text=True)
        except FileNotFoundError:
            raise CannotRun("adb is not on the PATH")
        if result.returncode != 0:
            raise CannotRun(f"adb {' '.join(arguments)} failed: {result.stderr.strip() or result.stdout.strip()}")
        return result.stdout

    def screen_size(self):
        sizes = re.findall(r"size: (\d+)x(\d+)", self.adb("shell", "wm", "size"))
        if not sizes:
            raise CannotRun("The screen size could not be read")
        width, height = sizes[-1]
        return int(width), int(height)

    def nodes(self):
        self.adb("shell", "rm", "-f", DUMP_FILE)
        self.adb("shell", "uiautomator", "dump", DUMP_FILE)
        xml = self.adb("shell", f"cat {DUMP_FILE} 2>/dev/null || true")
        return ElementTree.fromstring(xml).iter("node") if xml.strip() else []

    def find(self, matches):
        for node in self.nodes():
            if matches(node):
                return bounds_of(node)
        return None

    def tap(self, bounds):
        left, top, right, bottom = bounds
        self.adb("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))

    def swipe(self, start, end, millis):
        self.adb("shell", swipe_command(start, end, millis))


def bounds_of(node):
    return tuple(int(number) for number in re.findall(r"-?\d+", node.get("bounds")))


def swipe_command(start, end, millis):
    return " ".join(["input swipe", *(str(int(number)) for number in (*start, *end, millis))])


def open_app(device):
    device.adb("shell", "am", "force-stop", PACKAGE)
    device.adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MotifActivity")
    leave_first_screens(device)


def is_welcome_button(node):
    return node.get("text") == WELCOME_BUTTON


def is_leave_button(node):
    return node.get("text") in LEAVE_BUTTONS


def leave_first_screens(device):
    for _ in range(ATTEMPTS):
        nodes = list(device.nodes())
        welcome_button = next(filter(is_welcome_button, nodes), None)
        leave_button = next(filter(is_leave_button, nodes), None)
        button = leave_button if welcome_button is None else welcome_button
        if button is not None:
            device.tap(bounds_of(button))
        if leave_button is not None or any(map(is_card_title, nodes)):
            return
        time.sleep(1)
    raise CannotRun("None of Feed, Choose a model and Welcome shows")


def open_design(device, title):
    open_app(device)
    for _ in range(ATTEMPTS):
        bounds = device.find(lambda node: node.get("text") == title)
        if bounds:
            device.tap(bounds)
            time.sleep(1)
            return
        time.sleep(1)
    raise CannotRun(f"Design {title} not found")


def find_slider(device, label):
    width, height = device.screen_size()
    for _ in range(ATTEMPTS):
        bounds = device.find(lambda node: node.get("content-desc", "").startswith(f"{label}, "))
        if bounds:
            return bounds
        device.swipe((width // 2, height * 0.9), (width // 2, height * 0.7), 500)
        time.sleep(1)
    raise CannotRun(f"Slider {label} not found")


def drag(device, bounds):
    left, top, right, bottom = bounds
    middle = (top + bottom) // 2
    start = left + (right - left) * 0.15
    end = left + (right - left) * 0.85
    device.swipe((start, middle), (end, middle), GESTURE_MILLIS)


def is_card_title(node):
    title = node.get("text")
    return bool(title) and node.get("content-desc", "").startswith(f"{title}, ")


def find_card_tops(device):
    for _ in range(ATTEMPTS):
        tops = {node.get("text"): bounds_of(node)[1] for node in device.nodes() if is_card_title(node)}
        if tops:
            return tops
        time.sleep(1)
    raise CannotRun("Feed shows no designs")


def scrolled_percent(tops_before, tops_after, screen_height):
    titles = tops_before.keys() & tops_after.keys()
    distances = [abs(tops_after[title] - tops_before[title]) for title in titles]
    return 100 * max(distances, default=screen_height) / screen_height


def scroll_down_and_up(device, screen_size):
    width, height = screen_size
    low, high = (width // 2, height * 0.8), (width // 2, height * 0.35)
    millis = GESTURE_MILLIS // FEED_SWIPES
    down, up = swipe_command(low, high, millis), swipe_command(high, low, millis)
    device.adb("shell", " && ".join(down if index % 2 == 0 else up for index in range(FEED_SWIPES)))


def record_frames(device, gesture):
    device.adb("shell", "dumpsys", "gfxinfo", PACKAGE, "reset")
    gesture()
    return device.adb("shell", "dumpsys", "gfxinfo", PACKAGE)


def frame_times(info):
    histogram = re.search(r"^HISTOGRAM: (.*)$", info, re.MULTILINE)
    percentile = re.search(r"^90th percentile: (\d+)ms$", info, re.MULTILINE)
    if not histogram or not percentile:
        raise CannotRun("dumpsys gfxinfo has no frame times")
    counts = [(int(millis), int(count)) for millis, count in re.findall(r"(\d+)ms=(\d+)", histogram.group(1))]
    frames = sum(count for _, count in counts)
    if frames < MINIMUM_FRAMES:
        raise CannotRun(f"Only {frames} frames were drawn, at least {MINIMUM_FRAMES} are needed")
    within = sum(count for millis, count in counts if millis <= FRAME_LIMIT_MILLIS)
    return frames, 100 * within / frames, int(percentile.group(1))


def report(info, folder, name):
    folder.mkdir(parents=True, exist_ok=True)
    raw_file = folder / f"gfxinfo-{name}.txt"
    raw_file.write_text(info)
    print(f"raw file: {raw_file}")
    frames, percent, percentile = frame_times(info)
    print(f"frames={frames} within_32ms={percent:.1f}% p90={percentile}ms")
    passed = percent >= REQUIRED_PERCENT
    print("PASS" if passed else "FAIL")
    return 0 if passed else 1


def measure_slider(device, options):
    open_design(device, options.design)
    slider = find_slider(device, options.slider)
    info = record_frames(device, lambda: drag(device, slider))
    return report(info, Path(options.out), options.slider)


def measure_feed(device, options):
    open_app(device)
    screen_size = device.screen_size()
    tops_before = find_card_tops(device)
    info = record_frames(device, lambda: scroll_down_and_up(device, screen_size))
    scrolled = scrolled_percent(tops_before, find_card_tops(device), screen_size[1])
    print(f"scrolled={scrolled:.0f}% of the screen height")
    if scrolled < REQUIRED_SCROLL_PERCENT:
        raise CannotRun(f"Feed did not scroll by {REQUIRED_SCROLL_PERCENT}% of the screen height")
    return report(info, Path(options.out), "feed")


def parse_options():
    shared = argparse.ArgumentParser(add_help=False)
    shared.add_argument("--serial", required=True, help="serial from adb devices")
    shared.add_argument("--out", required=True, help="folder for the raw gfxinfo text")
    parser = argparse.ArgumentParser(
        description="Moves Motif for 2 seconds and reads the frame times that Android recorded.",
        epilog="Exit code 0: at least 90% of the frames within 32 ms. 1: fewer. 2: could not run. "
        "Measure a build that is not debuggable. Motif stays open.",
    )
    commands = parser.add_subparsers(required=True, metavar="{slider,feed}")
    slider = commands.add_parser("slider", parents=[shared], help="drags a slider of a design")
    slider.add_argument("--design", required=True, help="any name on the first screen of Feed")
    slider.add_argument("--slider", required=True, help='label of the slider, for example "Blur"')
    slider.set_defaults(measure=measure_slider)
    feed = commands.add_parser("feed", parents=[shared], help="scrolls Feed down and up again")
    feed.set_defaults(measure=measure_feed)
    return parser.parse_args()


def main():
    options = parse_options()
    try:
        device = Device(options.serial)
        device.adb("get-state")
        return options.measure(device, options)
    except CannotRun as problem:
        print(problem, file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
