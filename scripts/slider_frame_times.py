import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree
from pathlib import Path

PACKAGE = "dev.taiphuong.motif"
DUMP_FILE = "/data/local/tmp/motif-ui.xml"
DRAG_MILLIS = 2000
FRAME_LIMIT_MILLIS = 32
REQUIRED_PERCENT = 90
MINIMUM_FRAMES = 30
ATTEMPTS = 8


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
                return tuple(int(number) for number in re.findall(r"-?\d+", node.get("bounds")))
        return None

    def tap(self, bounds):
        left, top, right, bottom = bounds
        self.adb("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))

    def swipe(self, start, end, millis):
        self.adb("shell", "input", "swipe", *(str(int(number)) for number in (*start, *end, millis)))


def open_design(device, title):
    device.adb("shell", "am", "force-stop", PACKAGE)
    device.adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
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
    device.swipe((start, middle), (end, middle), DRAG_MILLIS)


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


def measure(options):
    device = Device(options.serial)
    device.adb("get-state")
    open_design(device, options.design)
    slider = find_slider(device, options.slider)
    device.adb("shell", "dumpsys", "gfxinfo", PACKAGE, "reset")
    drag(device, slider)
    info = device.adb("shell", "dumpsys", "gfxinfo", PACKAGE)
    folder = Path(options.out)
    folder.mkdir(parents=True, exist_ok=True)
    raw_file = folder / f"gfxinfo-{options.slider}.txt"
    raw_file.write_text(info)
    print(f"raw file: {raw_file}")
    frames, percent, percentile = frame_times(info)
    print(f"frames={frames} within_32ms={percent:.1f}% p90={percentile}ms")
    passed = percent >= REQUIRED_PERCENT
    print("PASS" if passed else "FAIL")
    return 0 if passed else 1


def parse_options():
    parser = argparse.ArgumentParser(
        description="Drags a slider of a design for 2 seconds and reads the frame times that Android recorded.",
        epilog="Exit code 0: at least 90% of the frames within 32 ms. 1: fewer. 2: could not run. "
        "Measure a build that is not debuggable. Motif stays open on Detail.",
    )
    parser.add_argument("--serial", required=True, help="serial from adb devices")
    parser.add_argument("--design", required=True, help='title in the feed, for example "Tidal Glass"')
    parser.add_argument("--slider", required=True, help='label of the slider, for example "Blur"')
    parser.add_argument("--out", required=True, help="folder for the raw gfxinfo text")
    return parser.parse_args()


def main():
    try:
        return measure(parse_options())
    except CannotRun as problem:
        print(problem, file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
