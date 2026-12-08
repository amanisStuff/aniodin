#!/usr/bin/env python3
"""
java_critic.py - Threshold-based "criticism" for Java complexity metrics.

Runs the java_complexity analyzer and compares each metric against thresholds.
Outputs a JSON or table report with numeric values, limits, and PASS/WARN/FAIL verdicts.

Usage:
    python scripts/java_critic.py <file_or_directory> [--pretty] [--format table] [--thresholds FILE]

Exit codes:
    0 - all metrics within limits (or only WARNs, unless --strict)
    2 - at least one FAIL (or WARN in --strict mode)
    1 - input/error
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from typing import Any, Dict, List, Optional

# Import sibling module (same directory).
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
if SCRIPT_DIR not in sys.path:
    sys.path.insert(0, SCRIPT_DIR)

from java_complexity import analyze_path, asdict  # type: ignore


# Default thresholds. "warn" and "fail" are numeric limits (exclusive upper bounds for PASS).
# Tune these in Phase 2 per project.
DEFAULT_THRESHOLDS: Dict[str, Dict[str, float]] = {
    "lines_code":              {"warn": 300, "fail": 600},
    "method_count":            {"warn": 15,  "fail": 30},
    "field_count":             {"warn": 10,  "fail": 20},
    "import_count":            {"warn": 15,  "fail": 30},
    "cyclomatic_total":        {"warn": 30,  "fail": 60},
    "cyclomatic_max_method":   {"warn": 10,  "fail": 20},
    "max_method_loc":          {"warn": 40,  "fail": 80},
    "avg_method_loc":          {"warn": 20,  "fail": 40},
    "max_nesting_depth":       {"warn": 4,   "fail": 6},
    "complexity_score":        {"warn": 100, "fail": 200},
}


def load_thresholds(path: Optional[str]) -> Dict[str, Dict[str, float]]:
    if not path:
        return DEFAULT_THRESHOLDS
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    # allow partial override
    merged = dict(DEFAULT_THRESHOLDS)
    for k, v in data.items():
        if isinstance(v, dict):
            merged[k] = {**merged.get(k, {}), **v}
    return merged


def verdict(value: float, warn: float, fail: float) -> str:
    if value > fail:
        return "FAIL"
    if value > warn:
        return "WARN"
    return "PASS"


def criticise_file(metrics: Dict[str, Any], thresholds: Dict[str, Dict[str, float]]) -> Dict[str, Any]:
    checks: List[Dict[str, Any]] = []
    fail_count = 0
    warn_count = 0
    for metric, limits in thresholds.items():
        if metric not in metrics:
            continue
        value = metrics[metric]
        if not isinstance(value, (int, float)):
            continue
        warn_limit = float(limits.get("warn", float("inf")))
        fail_limit = float(limits.get("fail", float("inf")))
        v = verdict(float(value), warn_limit, fail_limit)
        if v == "FAIL":
            fail_count += 1
        elif v == "WARN":
            warn_count += 1
        checks.append({
            "metric": metric,
            "value": value,
            "warn_limit": warn_limit,
            "fail_limit": fail_limit,
            "verdict": v,
        })

    overall = "FAIL" if fail_count > 0 else ("WARN" if warn_count > 0 else "PASS")
    return {
        "path": metrics.get("path"),
        "overall": overall,
        "fail_count": fail_count,
        "warn_count": warn_count,
        "checks": checks,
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


def render_critic_table(file_reports: List[Dict[str, Any]], summary: Dict[str, Any]) -> str:
    out: List[str] = []
    out.append("Java Complexity Criticism")
    out.append("")
    for report in file_reports:
        name = os.path.basename(str(report.get("path", ""))) or str(report.get("path", ""))
        out.append(f"File: {name}  (overall: {report['overall']}, fails: {report['fail_count']}, warns: {report['warn_count']})")
        headers = ["metric", "value", "warn_limit", "fail_limit", "verdict"]
        rows = []
        for c in report["checks"]:
            rows.append([
                str(c["metric"]),
                str(c["value"]),
                str(c["warn_limit"]),
                str(c["fail_limit"]),
                str(c["verdict"]),
            ])
        out.append(_format_table(headers, rows))
        out.append("")

    out.append("Summary")
    out.append(f"- files_analyzed: {summary['files_analyzed']}")
    out.append(f"- overall:        {summary['overall']}")
    out.append(f"- total_fails:    {summary['total_fails']}")
    out.append(f"- total_warns:    {summary['total_warns']}")
    return "\n".join(out)


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Criticize Java files using numeric complexity thresholds.")
    parser.add_argument("path", help="Path to a .java file or directory")
    parser.add_argument("--pretty", action="store_true", help="Pretty-print JSON")
    parser.add_argument("--format", choices=["json", "table"], default="json", help="Output format (default: json)")
    parser.add_argument("--thresholds", default=None, help="Path to JSON thresholds file (overrides defaults)")
    parser.add_argument("--strict", action="store_true", help="Exit code 2 on WARN as well as FAIL")
    args = parser.parse_args(argv)

    if not os.path.exists(args.path):
        msg = f"Path not found: {args.path}"
        if args.format == "json":
            print(json.dumps({"error": msg}), file=sys.stderr)
        else:
            print(f"Error: {msg}", file=sys.stderr)
        return 1

    try:
        thresholds = load_thresholds(args.thresholds)
    except Exception as e:
        msg = f"Failed to load thresholds: {e}"
        if args.format == "json":
            print(json.dumps({"error": msg}), file=sys.stderr)
        else:
            print(f"Error: {msg}", file=sys.stderr)
        return 1

    try:
        results = analyze_path(args.path)
    except Exception as e:
        if args.format == "json":
            print(json.dumps({"error": str(e)}), file=sys.stderr)
        else:
            print(f"Error: {e}", file=sys.stderr)
        return 1

    file_reports = [criticise_file(asdict(r), thresholds) for r in results]
    overall_fail = sum(r["fail_count"] for r in file_reports)
    overall_warn = sum(r["warn_count"] for r in file_reports)
    worst = "FAIL" if overall_fail > 0 else ("WARN" if overall_warn > 0 else "PASS")

    summary = {
        "files_analyzed": len(file_reports),
        "overall": worst,
        "total_fails": overall_fail,
        "total_warns": overall_warn,
    }
    payload = {
        "summary": summary,
        "files": file_reports,
    }

    if args.format == "table":
        print(render_critic_table(file_reports, summary))
    else:
        print(json.dumps(payload, indent=2 if args.pretty else None, ensure_ascii=False))

    if worst == "FAIL":
        return 2
    if args.strict and worst == "WARN":
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
