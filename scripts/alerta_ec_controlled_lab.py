#!/usr/bin/env python3
"""Laboratorio reproducible de ADB para ALERTA EC.

Solo usa comandos de lectura y `input keyevent`; nunca instala, desinstala ni borra datos.
Guarda datos completos por dispositivo y muestra únicamente un resumen.
"""
from __future__ import annotations

import argparse
import json
import re
import signal
import subprocess
import sys
import time
from pathlib import Path

PACKAGE = "com.clicktvdigital.alertaec"
ACTIVITY = f"{PACKAGE}/org.breezyweather.ui.main.MainActivity"
KEY_DOWN = "KEYCODE_DPAD_DOWN"
KEY_UP = "KEYCODE_DPAD_UP"
MAX_COMMAND_SECONDS = 15
STOP = False


def stop_handler(_signum: int, _frame: object) -> None:
    global STOP
    STOP = True


signal.signal(signal.SIGINT, stop_handler)
signal.signal(signal.SIGTERM, stop_handler)


def call(serial: str, args: list[str], timeout: float = MAX_COMMAND_SECONDS) -> tuple[int, str, float]:
    started = time.monotonic()
    try:
        result = subprocess.run(
            ["adb", "-s", serial, *args],
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            encoding="utf-8",
            errors="replace",
            timeout=timeout,
            check=False,
        )
        return result.returncode, result.stdout, (time.monotonic() - started) * 1000
    except subprocess.TimeoutExpired as error:
        output = error.stdout or ""
        if isinstance(output, bytes):
            output = output.decode(errors="replace")
        return 124, output + "\nTIMEOUT", (time.monotonic() - started) * 1000


def shell(serial: str, *args: str, timeout: float = MAX_COMMAND_SECONDS) -> tuple[int, str, float]:
    return call(serial, ["shell", *args], timeout)


def save(path: Path, content: str | bytes) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(content, bytes):
        path.write_bytes(content)
    else:
        path.write_text(content, encoding="utf-8")


def screenshot(serial: str, path: Path) -> bool:
    started = time.monotonic()
    try:
        result = subprocess.run(
            ["adb", "-s", serial, "exec-out", "screencap", "-p"],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            timeout=10,
            check=False,
        )
        save(path, result.stdout)
        return result.returncode == 0 and bool(result.stdout)
    except subprocess.TimeoutExpired:
        save(path, b"")
        return False


def foreground(serial: str) -> tuple[bool, str]:
    code, output, _ = shell(serial, "dumpsys", "activity", "activities", timeout=10)
    line = next((line.strip() for line in output.splitlines() if "mResumedActivity" in line or "topResumedActivity" in line), "")
    return code == 0 and PACKAGE in line, line


def mem_pss(serial: str, path: Path) -> int | None:
    code, output, _ = shell(serial, "dumpsys", "meminfo", PACKAGE, timeout=15)
    save(path, output)
    if code != 0:
        return None
    match = re.search(r"TOTAL\s+(\d+)", output)
    return int(match.group(1)) if match else None


def gfx_summary(serial: str, path: Path) -> dict[str, str | int | None]:
    code, output, _ = shell(serial, "dumpsys", "gfxinfo", PACKAGE, "framestats", timeout=20)
    save(path, output)
    summary: dict[str, str | int | None] = {"returncode": code}
    patterns = {
        "frames": r"(?:Total frames rendered|Total frames)[: ]+(\d+)",
        "janky_frames": r"Janky frames:\s+(\d+)",
        "high_input_latency": r"(?:Number\s+)?High input latency:\s+(\d+)",
        "slow_ui_thread": r"(?:Number\s+)?Slow UI thread:\s+(\d+)",
        "slow_issue_draw": r"(?:Number\s+)?Slow issue draw commands:\s+(\d+)",
        "frame_deadline_missed": r"(?:Number\s+)?Frame deadline missed:\s+(\d+)",
    }
    for key, pattern in patterns.items():
        match = re.search(pattern, output, re.IGNORECASE)
        summary[key] = int(match.group(1)) if match else None
    return summary


def refresh_rate(serial: str) -> str:
    _, output, _ = shell(serial, "dumpsys", "display", timeout=15)
    matches = re.findall(r"(?:refreshRate|fps)=([0-9.]+)", output, re.IGNORECASE)
    return ",".join(dict.fromkeys(matches)) or "no disponible"


def filtered_logs(serial: str, path: Path) -> None:
    _, output, _ = shell(serial, "logcat", "-d", "-t", "1200", timeout=20)
    lines = [line for line in output.splitlines() if re.search(r"FATAL EXCEPTION|ANR in|AlertaEcFocus|AlertaEcStartup", line)]
    save(path, "\n".join(lines) + ("\n" if lines else ""))


def measure_event(serial: str, key: str, directory: Path, index: int) -> dict[str, object]:
    focused_before, focus_before = foreground(serial)
    code, output, elapsed = shell(serial, "input", "keyevent", key, timeout=15)
    focused_after, focus_after = foreground(serial)
    save(directory / f"event-{index:02d}.txt", output)
    return {
        "key": key,
        "returncode": code,
        "milliseconds": round(elapsed, 2),
        "focused_before": focused_before,
        "focused_after": focused_after,
        "focus_before": focus_before,
        "focus_after": focus_after,
    }


def measure_group(serial: str, keys: list[str], directory: Path) -> dict[str, object]:
    focused_before, focus_before = foreground(serial)
    code, output, elapsed = shell(serial, "input", "keyevent", *keys, timeout=30)
    focused_after, focus_after = foreground(serial)
    save(directory / "grouped-input.txt", output)
    return {
        "keys": keys,
        "returncode": code,
        "milliseconds": round(elapsed, 2),
        "focused_before": focused_before,
        "focused_after": focused_after,
        "focus_before": focus_before,
        "focus_after": focus_after,
        "semantic_note": "input keyevent con varios códigos; no usa --longpress y no se interpreta como pulsación prolongada",
    }


def navigation(serial: str, root: Path, name: str, keys: list[str], repetitions: int, interval: float) -> list[dict[str, object]]:
    results = []
    for repetition in range(1, repetitions + 1):
        if STOP:
            break
        directory = root / "navigation" / f"{name}-{repetition:02d}"
        directory.mkdir(parents=True, exist_ok=True)
        shell(serial, "dumpsys", "gfxinfo", PACKAGE, "reset", timeout=10)
        before_focus, focus_line = foreground(serial)
        before_pss = mem_pss(serial, directory / "mem-before.txt")
        started = time.monotonic()
        completed = 0
        timings = []
        for key in keys:
            if STOP:
                break
            code, output, elapsed = shell(serial, "input", "keyevent", key, timeout=15)
            save(directory / f"input-{completed + 1:02d}.txt", output)
            timings.append(round(elapsed, 2))
            if code != 0:
                break
            completed += 1
            time.sleep(interval)
        duration = round((time.monotonic() - started) * 1000, 2)
        after_focus, after_focus_line = foreground(serial)
        after_pss = mem_pss(serial, directory / "mem-after.txt")
        gfx = gfx_summary(serial, directory / "gfxinfo.txt")
        try:
            filtered_logs(serial, directory / "events.log")
        except Exception as error:
            save(directory / "events.log", f"No se pudo filtrar logcat: {error}\n")
        screenshot(serial, directory / "after.png")
        result = {
            "scenario": name,
            "repetition": repetition,
            "requested": len(keys),
            "completed": completed,
            "duration_ms": duration,
            "event_ms": timings,
            "focus_before": before_focus,
            "focus_after": after_focus,
            "focus_line_before": focus_line,
            "focus_line_after": after_focus_line,
            "pss_before_kb": before_pss,
            "pss_after_kb": after_pss,
            "gfx": gfx,
        }
        save(directory / "summary.json", json.dumps(result, ensure_ascii=False, indent=2))
        results.append(result)
    return results


def idle(serial: str, root: Path, seconds: int) -> dict[str, object]:
    directory = root / "idle" / f"{seconds}s"
    directory.mkdir(parents=True, exist_ok=True)
    shell(serial, "dumpsys", "gfxinfo", PACKAGE, "reset", timeout=10)
    before_focus, focus_before_line = foreground(serial)
    before_pss = mem_pss(serial, directory / "mem-before.txt")
    before = gfx_summary(serial, directory / "gfx-before.txt")
    started = time.monotonic()
    deadline = started + seconds
    while time.monotonic() < deadline and not STOP:
        time.sleep(min(5, max(0, deadline - time.monotonic())))
    after_focus, focus_after_line = foreground(serial)
    after_pss = mem_pss(serial, directory / "mem-after.txt")
    after = gfx_summary(serial, directory / "gfx-after.txt")
    filtered_logs(serial, directory / "events.log")
    result = {
        "seconds_requested": seconds,
        "seconds_effective": round(time.monotonic() - started, 2),
        "focus_before": before_focus,
        "focus_after": after_focus,
        "focus_line_before": focus_before_line,
        "focus_line_after": focus_after_line,
        "pss_before_kb": before_pss,
        "pss_after_kb": after_pss,
        "gfx_before": before,
        "gfx_after": after,
        "rendering_changed": before.get("frames") != after.get("frames"),
    }
    save(directory / "summary.json", json.dumps(result, ensure_ascii=False, indent=2))
    return result


def run_device(serial: str, root: Path, args: argparse.Namespace) -> dict[str, object]:
    device_root = root / serial.replace(":", "_")
    device_root.mkdir(parents=True, exist_ok=True)
    if args.launch:
        call(serial, ["shell", "am", "start", "-n", ACTIVITY], timeout=20)
        time.sleep(2)
    code, props, _ = shell(serial, "getprop", timeout=10)
    save(device_root / "getprop.txt", props)
    _, package, _ = shell(serial, "dumpsys", "package", PACKAGE, timeout=20)
    save(device_root / "package.txt", package)
    focused, focus_line = foreground(serial)
    metadata = {
        "serial": serial,
        "getprop_returncode": code,
        "foreground_initial": focused,
        "foreground_line_initial": focus_line,
        "refresh_rates": refresh_rate(serial),
    }
    save(device_root / "before.png", b"")
    metadata["screenshot_initial"] = screenshot(serial, device_root / "before.png")
    if not focused:
        metadata["status"] = "BLOQUEADA: ALERTA EC no está en primer plano"
        save(device_root / "device.json", json.dumps(metadata, ensure_ascii=False, indent=2))
        return metadata

    latency = []
    individual = []
    for index in range(1, 11):
        _, _, elapsed = shell(serial, "true", timeout=15)
        latency.append(round(elapsed, 2))
        individual.append(measure_event(serial, KEY_DOWN, device_root / "individual", index))
    grouped = measure_group(serial, [KEY_DOWN] * 10, device_root / "grouped")
    metadata["adb_true_ms"] = latency
    metadata["keyevent_individual"] = individual
    metadata["keyevent_grouped"] = grouped
    metadata["navigation"] = navigation(
        serial,
        device_root,
        "down",
        [KEY_DOWN] * 10,
        args.repetitions,
        args.interval,
    )
    metadata["navigation"] += navigation(
        serial,
        device_root,
        "up",
        [KEY_UP] * 10,
        args.repetitions,
        args.interval,
    )
    metadata["navigation"] += navigation(
        serial,
        device_root,
        "alternating",
        [KEY_DOWN, KEY_UP] * 5,
        args.repetitions,
        args.interval,
    )
    metadata["idle"] = [idle(serial, device_root, seconds) for seconds in args.idle]
    metadata["status"] = "APROBADA" if not STOP else "CANCELADA"
    try:
        filtered_logs(serial, device_root / "events.log")
    except Exception as error:
        save(device_root / "events.log", f"No se pudo filtrar logcat: {error}\n")
    screenshot(serial, device_root / "after.png")
    save(device_root / "device.json", json.dumps(metadata, ensure_ascii=False, indent=2))
    return metadata


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--serial", action="append", required=True, help="serial ADB; se puede repetir")
    parser.add_argument("--out", type=Path, default=Path("build/alerta-ec-controlled-lab"))
    parser.add_argument("--launch", action="store_true", help="abre MainActivity si no está en primer plano")
    parser.add_argument("--repetitions", type=int, default=3)
    parser.add_argument("--interval", type=float, default=0.25)
    parser.add_argument("--idle", type=int, nargs="+", default=[30, 60])
    args = parser.parse_args()
    if not 1 <= args.repetitions <= 3 or args.interval < 0 or any(value < 1 or value > 300 for value in args.idle):
        print("Parámetros fuera de los límites seguros", file=sys.stderr)
        return 64
    args.out.mkdir(parents=True, exist_ok=True)
    results = []
    for serial in args.serial:
        if STOP:
            break
        results.append(run_device(serial, args.out, args))
    save(args.out / "lab-summary.json", json.dumps(results, ensure_ascii=False, indent=2))
    for result in results:
        print(f"{result['serial']}: {result['status']} refresh={result.get('refresh_rates')} foreground={result.get('foreground_initial')}")
    return 130 if STOP else 0


if __name__ == "__main__":
    raise SystemExit(main())
