#!/usr/bin/env python3
"""Build and run the SVG Studio Java/Swing app.

Usage:
  python build_run.py              # build + run Swing GUI
  python build_run.py --run demo   # build + run headless demo (exports out/scene.svg)
  python build_run.py --run test   # build + run numeric tests
  python build_run.py --run smoke  # build + run headless Swing-flow smoke test
  python build_run.py --build-only # compile only
"""
from __future__ import annotations

import argparse
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent
SRC = ROOT / "src" / "svgstudio"
OUT = ROOT / "out"

MAINS = {
    "app": "svgstudio.app.SwingApp",
    "demo": "svgstudio.demo.DemoMain",
    "test": "svgstudio.tests.CurveTracerTest",
    "smoke": "svgstudio.tests.SwingAppSmokeTest",
}


def java_sources() -> list[str]:
    return [str(p) for p in sorted(SRC.rglob("*.java"))]


def run_cmd(cmd: list[str]) -> int:
    print("+ " + " ".join(cmd))
    proc = subprocess.run(cmd, cwd=str(ROOT))
    return proc.returncode


def build() -> int:
    if not SRC.exists():
        print(f"ERROR: source directory not found: {SRC}", file=sys.stderr)
        return 1
    sources = java_sources()
    if not sources:
        print(f"ERROR: no .java files found under {SRC}", file=sys.stderr)
        return 1

    javac = shutil.which("javac")
    if not javac:
        print("ERROR: 'javac' not found on PATH. Install a JDK and ensure javac is available.", file=sys.stderr)
        return 1

    if OUT.exists():
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True, exist_ok=True)

    cmd = [javac, "-d", str(OUT), *sources]
    print(f"Building {len(sources)} Java sources -> {OUT}")
    rc = run_cmd(cmd)
    if rc != 0:
        print("BUILD FAILED", file=sys.stderr)
        return rc
    print("BUILD OK")
    return 0


def run_main(main_class: str) -> int:
    java = shutil.which("java")
    if not java:
        print("ERROR: 'java' not found on PATH. Install a JDK/JRE and ensure java is available.", file=sys.stderr)
        return 1
    cmd = [java, "-cp", str(OUT), main_class]
    print(f"Running {main_class}")
    return run_cmd(cmd)


def main() -> int:
    parser = argparse.ArgumentParser(description="Build and run SVG Studio (Java/Swing).")
    parser.add_argument(
        "--run",
        choices=sorted(MAINS.keys()),
        default="app",
        help="What to run after build (default: app = Swing GUI).",
    )
    parser.add_argument("--no-build", action="store_true", help="Skip compilation (use existing out/).")
    parser.add_argument("--build-only", action="store_true", help="Compile only; do not run.")
    args = parser.parse_args()

    if not args.no_build:
        rc = build()
        if rc != 0:
            return rc
    elif not OUT.exists():
        print(f"ERROR: --no-build requested but {OUT} does not exist", file=sys.stderr)
        return 1

    if args.build_only:
        return 0

    return run_main(MAINS[args.run])


if __name__ == "__main__":
    raise SystemExit(main())
