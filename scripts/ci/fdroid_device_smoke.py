"""Exercise the release APK on an isolated AOSP emulator with synthetic preview accounts."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.koamishin.koakademy"
OUT = Path(sys.argv[1])
OUT.mkdir(parents=True, exist_ok=True)


def adb(*args, timeout=30):
    return subprocess.check_output(["adb", *args], timeout=timeout)


def shell(*args, timeout=30):
    return adb("shell", *args, timeout=timeout).decode(errors="replace").strip()


def dump():
    shell("rm", "-f", "/sdcard/ko-smoke.xml")
    shell("uiautomator", "dump", "/sdcard/ko-smoke.xml", timeout=25)
    data = adb("exec-out", "cat", "/sdcard/ko-smoke.xml")
    (OUT / "last-ui.xml").write_bytes(data)
    return ET.fromstring(data)


def nodes_with(root, label, exact=True):
    target = label.casefold()
    matches = []
    for n in root.iter("node"):
        if n.get("package") != PACKAGE or n.get("enabled") != "true":
            continue
        values = [n.get("text", "").casefold(), n.get("content-desc", "").casefold()]
        if any(v == target if exact else target in v for v in values):
            b = [int(i) for i in re.findall(r"\d+", n.get("bounds", ""))]
            if len(b) == 4 and b[2] > b[0] and b[3] > b[1]:
                matches.append((n, b))
    return matches


def accept_preview_notifications(root):
    # Android 13+ asks on first login after a fresh data clear. Only handle the
    # exact notification request from the system permission controller on this
    # disposable, offline emulator; never dismiss arbitrary system dialogs.
    controller = "com.android.permissioncontroller"
    message = any(n.get("package") == controller
                  and n.get("resource-id") == controller + ":id/permission_message"
                  and n.get("text") == "Allow KoAkademy to send you notifications?"
                  for n in root.iter("node"))
    if not message:
        return False
    buttons = [n for n in root.iter("node")
               if n.get("package") == controller
               and n.get("resource-id") == controller + ":id/permission_allow_button"
               and n.get("enabled") == "true" and n.get("clickable") == "true"]
    assert len(buttons) == 1, "Expected one notification permission allow button"
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", buttons[0].get("bounds", "")))
    assert x2 > x1 and y2 > y1
    shell("input", "tap", str((x1+x2)//2), str((y1+y2)//2))
    print("Accepted Android notification permission in offline preview", flush=True)
    return True


def wait_for(label, exact=True, seconds=90, scroll=False, notifications=False):
    deadline = time.monotonic() + seconds
    misses = 0
    while time.monotonic() < deadline:
        try:
            root = dump()
        except (subprocess.SubprocessError, ET.ParseError):
            time.sleep(1)
            continue
        if notifications and accept_preview_notifications(root):
            notifications = False
            time.sleep(1)
            continue
        matches = nodes_with(root, label, exact)
        if matches:
            return matches
        misses += 1
        if scroll and misses in (2, 4, 6):
            shell("input", "swipe", "540", "1750", "540", "850", "400")
        time.sleep(1)
    pid = subprocess.run(["adb", "shell", "pidof", PACKAGE], capture_output=True, timeout=10)
    print("App process:", pid.stdout.decode(errors="replace").strip() or "not running", flush=True)
    raise AssertionError(f"Visible app element not found: {label}")


def tap(label, exact=True, bottom=False, scroll=False):
    matches = wait_for(label, exact, scroll=scroll)
    actionable = [m for m in matches if m[0].get("clickable") == "true"]
    if actionable:
        matches = actionable
    _, bounds = max(matches, key=lambda x: x[1][1]) if bottom else matches[0]
    print("tap", label, bounds, flush=True)
    x1, y1, x2, y2 = bounds
    shell("input", "tap", str((x1+x2)//2), str((y1+y2)//2))
    time.sleep(0.75)


def screenshot(name):
    time.sleep(1)
    png = adb("exec-out", "screencap", "-p")
    if not png.startswith(b"\x89PNG\r\n\x1a\n"):
        raise AssertionError("Invalid screenshot")
    (OUT / (name + ".png")).write_bytes(png)
    print("captured", name, flush=True)


def launcher_component():
    return shell("cmd", "package", "resolve-activity", "--brief",
                 "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER",
                 "-p", PACKAGE).splitlines()[-1]


def assert_preview_launcher():
    component = launcher_component()
    assert component.endswith("/com.example.myapplication.LauncherCobalt"), component
    foreground = shell("dumpsys", "activity", "activities")
    assert any("MainActivity" in line and PACKAGE in line for line in foreground.splitlines()
               if "mResumedActivity" in line or "topResumedActivity" in line), "Portal activity is not resumed"
    print("Cobalt launcher alias selected; stable MainActivity remains foreground", flush=True)


def launch_preview(capture=False):
    shell("am", "force-stop", PACKAGE)
    result = shell("pm", "clear", PACKAGE)
    assert "Success" in result
    if capture:
        assert launcher_component().endswith("/com.example.myapplication.LauncherTerracotta")
    shell("monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
    wait_for("Continue", seconds=100)
    if capture:
        screenshot("01-onboarding")
    tap("Skip")
    wait_for("Try preview")
    if capture:
        screenshot("02-connect-campus")
    tap("Try preview")
    wait_for("QUICK PREVIEW", scroll=True)
    if capture:
        screenshot("03-preview-login")


try:
    for proprietary in ("com.google.android.gms", "com.google.android.gsf", "com.android.vending"):
        assert not shell("pm", "list", "packages", proprietary), f"Unexpected package: {proprietary}"
    print("AOSP emulator without GMS, GSF or Play Store", flush=True)
    print("Android API", shell("getprop", "ro.build.version.sdk"), flush=True)
    # Prevent test traffic to any institution. Only the app's bundled preview data is used.
    shell("svc", "wifi", "disable")
    shell("svc", "data", "disable")
    launch_preview(capture=True)
    tap("Student", scroll=True)
    wait_for("2024-00123", exact=False)
    tap("Sign in", bottom=True, scroll=True)
    wait_for("Home", notifications=True)
    wait_for("Schedule")
    assert_preview_launcher()
    screenshot("04-student-home")
    # Return via the new drawer alias, without clearing or restarting app data.
    shell("input", "keyevent", "KEYCODE_HOME")
    shell("monkey", "-p", PACKAGE, "-c", "android.intent.category.LAUNCHER", "1")
    wait_for("Home")
    wait_for("Schedule")
    assert_preview_launcher()
    tap("Schedule", bottom=True)
    wait_for("Schedule")
    wait_for("Day timeline")
    wait_for("Week matrix")
    wait_for("Discrete Mathematics")
    screenshot("05-student-schedule")
    tap("Grades", bottom=True)
    wait_for("PDF slip")
    screenshot("06-student-grades")
    launch_preview()
    tap("Faculty", scroll=True)
    wait_for("F-2019-004", exact=False)
    tap("Sign in", bottom=True, scroll=True)
    wait_for("Good day,", exact=False, notifications=True)
    assert_preview_launcher()
    screenshot("07-faculty-home")
    tap("Classes", bottom=True)
    wait_for("Classes & schedule")
    screenshot("08-faculty-classes")
    print("PASS: offline onboarding, both preview logins and student/faculty screen navigation.", flush=True)
    (OUT / "result.txt").write_text("PASS: AOSP API 35 without Google services; installed release APK with disposable test signature; offline onboarding, student/faculty preview sign-in, Cobalt launcher switch and relaunch, schedule, grades and classes screens. Live school login, real biometrics and camera not exercised.\n")
except Exception as exc:
    print(f"FAIL: {exc}", flush=True)
    (OUT / "result.txt").write_text(f"FAIL: {exc}\n")
    try:
        screenshot("failure")
    except Exception:
        pass
    raise
