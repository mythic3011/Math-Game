#!/usr/bin/env python3
"""Check the menu and first timed question on a fresh, offline Android AVD."""

import argparse
import os
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET


PACKAGE = "com.mythic3011.itp4501_assignment"
UI_DUMP = "/data/local/tmp/math-smoke.xml"


def timer_seconds(text):
    match = re.fullmatch(r"(\d+):([0-5]\d)", text)
    if match is None:
        raise SystemExit(f"Invalid game timer: {text!r}")
    return int(match[1]) * 60 + int(match[2])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--avd", required=True)
    parser.add_argument("--apk", required=True, type=Path)
    args = parser.parse_args()
    if not re.fullmatch(r"emulator-\d+", args.serial) or not args.avd.startswith("math-smoke-"):
        parser.error("Use a disposable math-smoke- AVD and its emulator serial")
    if not args.apk.is_file():
        parser.error("Build the debug APK before running this check")

    sdk = os.environ.get("ANDROID_HOME")
    adb = str(Path(sdk) / "platform-tools/adb") if sdk else "adb"

    def run(*parts, timeout=20):
        return subprocess.check_output([adb, "-s", args.serial, *parts], text=True, timeout=timeout)

    def ui_snapshots(required_ids):
        deadline = time.monotonic() + 20
        while time.monotonic() < deadline:
            xml = run(
                "shell",
                f"rm -f {UI_DUMP} && uiautomator dump {UI_DUMP} >/dev/null && "
                f"if test -s {UI_DUMP}; then cat {UI_DUMP}; fi",
            )
            if xml:
                prefix = PACKAGE + ":id/"
                nodes = {
                    node.get("resource-id", "").removeprefix(prefix): node
                    for node in ET.fromstring(xml).iter("node")
                    if node.get("resource-id", "").startswith(prefix)
                }
                if required_ids <= nodes.keys():
                    yield nodes
            time.sleep(0.25)

    if run("emu", "avd", "name").splitlines()[0].strip() != args.avd:
        raise SystemExit("AVD name does not match the target serial")
    if f"package:{PACKAGE}" in run("shell", "pm", "list", "packages", PACKAGE).splitlines():
        raise SystemExit("App already installed. Use a fresh disposable AVD.")

    run("shell", "cmd", "connectivity", "airplane-mode", "enable")
    run("shell", "svc", "wifi", "disable")
    run("shell", "svc", "data", "disable")
    if run("shell", "settings", "get", "global", "airplane_mode_on").strip() != "1":
        raise SystemExit("Airplane mode is required before installing the app")
    if "Active default network: none" not in run("shell", "dumpsys", "connectivity"):
        raise SystemExit("The AVD must have no active default network before installing the app")

    run("install", str(args.apk), timeout=60)
    run("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")

    menu = next(ui_snapshots({"btnGame"}), None)
    if menu is None:
        raise SystemExit("Start button did not appear")
    button = menu["btnGame"]
    bounds = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", button.get("bounds", ""))
    if bounds is None or button.get("enabled") != "true":
        raise SystemExit("Start button is unavailable")
    left, top, right, bottom = map(int, bounds.groups())
    if left >= right or top >= bottom:
        raise SystemExit("Start button has empty bounds")
    run("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))

    initial_timer = None
    game = ui_snapshots({"tvQuestionNumber", "tvTimer", "tvQuestion", "etAnswer"})
    for nodes in game:
        label = nodes["tvQuestionNumber"].get("text", "").strip()
        question = re.search(r"(\d+)/(\d+)$", label)
        if question is None or int(question[1]) != 1 or int(question[2]) < 1:
            raise SystemExit(f"Expected the first question, saw {label!r}")
        if not nodes["tvQuestion"].get("text", "").strip():
            raise SystemExit("The first arithmetic question is empty")
        if nodes["etAnswer"].get("enabled") != "true":
            raise SystemExit("The first question's answer field is disabled")
        seconds = timer_seconds(nodes["tvTimer"].get("text", ""))
        if initial_timer is None:
            initial_timer = seconds
        elif seconds > initial_timer:
            print(f"PASS: clean install opened question 1 and its timer advanced from {initial_timer}s to {seconds}s")
            return

    if initial_timer is None:
        raise SystemExit("First question did not appear")
    raise SystemExit("The first question's timer did not increase")


if __name__ == "__main__":
    main()
