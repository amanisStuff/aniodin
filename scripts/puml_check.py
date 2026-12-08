#!/usr/bin/env python3
r"""
puml_check.py - Basic validation/"tests" for PlantUML (.puml) diagrams.

Returns numeric pass/fail results as JSON or a table.

Checks (always):
- file is readable and not empty
- contains @startuml and @enduml markers

Optional (when --plantuml-jar is provided or PLANTUML_JAR is set):
- PlantUML render/syntax smoke test via: java -jar plantuml.jar -tsvg ...

Usage:
    python scripts/puml_check.py docs/uml --format table
    python scripts/puml_check.py diagram.puml --plantuml-jar C:\tools\plantuml.jar --pretty

Exit codes:
    0 - all checks passed
    2 - one or more failures
    1 - input/error
"""

from __future__ import annotations

import argparse
import json
import os
import shutil
import subprocess
import sys
import tempfile
from dataclasses import asdict, dataclass, field
from typing import List, Optional


@dataclass
class PumlResult:
    path: str
    exists: bool
    non_empty: bool
    has_startuml: bool
    has_enduml: bool
    render_checked: bool
    render_passed: Optional[bool]
    passed: bool
    errors: List[str] = field(default_factory=list)


def collect_puml_files(target: str) -> List[str]:
    if os.path.isfile(target):
        return [target]
    files: List[str] = []
    for root, _dirs, filenames in os.walk(target):
        for name in sorted(filenames):
            if name.lower().endswith(".puml"):
                files.append(os.path.join(root, name))
    return sorted(files)


def read_text(path: str) -> str:
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        return f.read()


def check_static(path: str) -> PumlResult:
    errors: List[str] = []
    exists = os.path.isfile(path)
    if not exists:
        return PumlResult(
            path=path,
            exists=False,
            non_empty=False,
            has_startuml=False,
            has_enduml=False,
            render_checked=False,
            render_passed=None,
            passed=False,
            errors=[f"File not found: {path}"],
        )

    text = read_text(path)
    non_empty = len(text.strip()) > 0
    lower = text.lower()
    has_start = "@startuml" in lower
    has_end = "@enduml" in lower

    if not non_empty:
        errors.append("File is empty")
    if not has_start:
        errors.append("Missing @startuml")
    if not has_end:
        errors.append("Missing @enduml")

    passed = non_empty and has_start and has_end
    return PumlResult(
        path=path,
        exists=True,
        non_empty=non_empty,
        has_startuml=has_start,
        has_enduml=has_end,
        render_checked=False,
        render_passed=None,
        passed=passed,
        errors=errors,
    )


def check_render(path: str, plantuml_jar: str, timeout_sec: int = 60) -> tuple[bool, Optional[str]]:
    """Render to SVG in a temp dir. Returns (passed, error_message)."""
    if not os.path.isfile(plantuml_jar):
        return False, f"plantuml.jar not found: {plantuml_jar}"
    java = shutil.which("java")
    if not java:
        return False, "java executable not found on PATH"

    with tempfile.TemporaryDirectory(prefix="puml_check_") as tmp:
        cmd = [
            java, "-jar", plantuml_jar,
            "-tsvg",
            "-o", tmp,
            path,
        ]
        try:
            proc = subprocess.run(
                cmd,
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                text=True,
                timeout=timeout_sec,
                shell=False,
            )
        except subprocess.TimeoutExpired:
            return False, f"Render timed out after {timeout_sec}s"
        except Exception as e:
            return False, f"Render failed to start: {e}"

        if proc.returncode != 0:
            detail = (proc.stderr or proc.stdout or "").strip()
            # Keep error short but informative.
            if len(detail) > 400:
                detail = detail[:400] + "..."
            return False, f"PlantUML exit code {proc.returncode}: {detail or 'no output'}"

        # Confirm an svg was produced (names can vary with @startuml name).
        svgs = [n for n in os.listdir(tmp) if n.lower().endswith(".svg")]
        if not svgs:
            # Some diagrams may produce other outputs; treat as soft failure with info.
            detail = (proc.stderr or proc.stdout or "").strip()
            return False, f"Render reported success but no .svg produced. {detail}".strip()

    return True, None


def analyze(target: str, plantuml_jar: Optional[str] = None, timeout_sec: int = 60) -> List[PumlResult]:
    files = collect_puml_files(target)
    if not files:
        raise FileNotFoundError(f"No .puml files found at: {target}")
    results: List[PumlResult] = []
    for fp in files:
        r = check_static(fp)
        if plantuml_jar and r.exists:
            ok, err = check_render(fp, plantuml_jar, timeout_sec=timeout_sec)
            r.render_checked = True
            r.render_passed = ok
            if not ok and err:
                r.errors.append(err)
            r.passed = r.passed and ok
        results.append(r)
    return results


def build_summary(results: List[PumlResult]) -> dict:
    total = len(results)
    passed = sum(1 for r in results if r.passed)
    failed = total - passed
    static_fail = sum(1 for r in results if not (r.non_empty and r.has_startuml and r.has_enduml))
    render_checked = sum(1 for r in results if r.render_checked)
    render_failed = sum(1 for r in results if r.render_checked and not r.render_passed)
    return {
        "files_found": total,
        "passed": passed,
        "failed": failed,
        "static_failures": static_fail,
        "render_checked": render_checked,
        "render_failures": render_failed,
    }


def _format_table(headers: List[str], rows: List[List[str]]) -> str:
    widths = [len(h) for h in headers]
    for row in rows:
        for i, cell in enumerate(row):
            widths[i] = max(widths[i], len(cell))

    def fmt_row(row: List[str]) -> str:
        return "| " + " | ".join(cell.ljust(widths[i]) for i, cell in enumerate(row)) + " |"

    sep = "|-" + "-|-".join("-" * w for w in widths) + "-|"
    lines = [fmt_row(headers), sep]
    for row in rows:
        lines.append(fmt_row(row))
    return "\n".join(lines)


def render_table(results: List[PumlResult], summary: dict) -> str:
    headers = ["file", "startuml", "enduml", "non_empty", "render", "passed", "errors"]
    rows: List[List[str]] = []
    for r in results:
        render = "-" if not r.render_checked else ("PASS" if r.render_passed else "FAIL")
        rows.append([
            os.path.basename(r.path) or r.path,
            "yes" if r.has_startuml else "NO",
            "yes" if r.has_enduml else "NO",
            "yes" if r.non_empty else "NO",
            render,
            "PASS" if r.passed else "FAIL",
            str(len(r.errors)),
        ])
    out: List[str] = []
    out.append("PlantUML Check Results")
    out.append("")
    out.append(_format_table(headers, rows))
    out.append("")
    out.append("Summary")
    for k, v in summary.items():
        out.append(f"- {k}: {v}")
    # Show error details for failures
    failures = [r for r in results if r.errors]
    if failures:
        out.append("")
        out.append("Details")
        for r in failures:
            name = os.path.basename(r.path) or r.path
            for err in r.errors:
                out.append(f"- {name}: {err}")
    return "\n".join(out)


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Validate PlantUML (.puml) diagrams and return numeric results.")
    parser.add_argument("path", help="Path to a .puml file or directory")
    parser.add_argument("--format", choices=["json", "table"], default="json", help="Output format (default: json)")
    parser.add_argument("--pretty", action="store_true", help="Pretty-print JSON")
    parser.add_argument("--plantuml-jar", default=os.environ.get("PLANTUML_JAR"),
                        help="Path to plantuml.jar for render/syntax smoke test (or set PLANTUML_JAR)")
    parser.add_argument("--timeout", type=int, default=60, help="Render timeout per file in seconds (default: 60)")
    args = parser.parse_args(argv)

    if not os.path.exists(args.path):
        msg = f"Path not found: {args.path}"
        if args.format == "json":
            print(json.dumps({"error": msg}), file=sys.stderr)
        else:
            print(f"Error: {msg}", file=sys.stderr)
        return 1

    try:
        results = analyze(args.path, plantuml_jar=args.plantuml_jar, timeout_sec=args.timeout)
    except FileNotFoundError as e:
        if args.format == "json":
            print(json.dumps({"error": str(e)}), file=sys.stderr)
        else:
            print(f"Error: {e}", file=sys.stderr)
        return 1

    summary = build_summary(results)
    payload = {"summary": summary, "files": [asdict(r) for r in results]}

    if args.format == "table":
        print(render_table(results, summary))
    else:
        print(json.dumps(payload, indent=2 if args.pretty else None, ensure_ascii=False))

    return 2 if summary["failed"] > 0 else 0


if __name__ == "__main__":
    raise SystemExit(main())
