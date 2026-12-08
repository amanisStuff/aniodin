#!/usr/bin/env python3
"""
java_complexity.py - Heuristic complexity scorer for Java source files.

Outputs numerical metrics per .java file as JSON (stdout) or as a table.
No external dependencies (standard library only).

Usage:
    python scripts/java_complexity.py <file_or_directory> [--pretty] [--format table]

Examples:
    python scripts/java_complexity.py src/Main.java
    python scripts/java_complexity.py src/ --pretty
    python scripts/java_complexity.py src/ --format table
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from dataclasses import asdict, dataclass
from typing import List, Optional


@dataclass
class FileMetrics:
    path: str
    lines_total: int
    lines_code: int
    lines_comment: int
    lines_blank: int
    class_count: int
    method_count: int
    field_count: int
    import_count: int
    cyclomatic_total: int
    cyclomatic_max_method: int
    max_method_loc: int
    avg_method_loc: float
    max_nesting_depth: int
    complexity_score: float


# -----------------------------
# Text normalization helpers
# -----------------------------

def strip_comments_and_strings(source: str) -> str:
    """Remove comments and string/char literals while preserving newlines and length roughly.

    This reduces false positives when counting keywords/operators.
    """
    result: List[str] = []
    i = 0
    n = len(source)
    state = "normal"  # normal, line_comment, block_comment, string, char
    while i < n:
        ch = source[i]
        nxt = source[i + 1] if i + 1 < n else ""

        if state == "normal":
            if ch == "/" and nxt == "/":
                result.append("  ")
                i += 2
                state = "line_comment"
            elif ch == "/" and nxt == "*":
                result.append("  ")
                i += 2
                state = "block_comment"
            elif ch == '"':
                result.append(" ")
                i += 1
                state = "string"
            elif ch == "'":
                result.append(" ")
                i += 1
                state = "char"
            else:
                result.append(ch)
                i += 1
        elif state == "line_comment":
            if ch == "\n":
                result.append("\n")
                state = "normal"
            else:
                result.append(" ")
            i += 1
        elif state == "block_comment":
            if ch == "*" and nxt == "/":
                result.append("  ")
                i += 2
                state = "normal"
            else:
                result.append("\n" if ch == "\n" else " ")
                i += 1
        elif state == "string":
            if ch == "\\":
                # skip escaped char
                result.append(" ")
                if nxt == "\n":
                    result.append("\n")
                    i += 2
                else:
                    result.append(" " if nxt else "")
                    i += 2
            elif ch == '"':
                result.append(" ")
                i += 1
                state = "normal"
            else:
                result.append("\n" if ch == "\n" else " ")
                i += 1
        elif state == "char":
            if ch == "\\":
                result.append(" ")
                result.append(" " if nxt else "")
                i += 2
            elif ch == "'":
                result.append(" ")
                i += 1
                state = "normal"
            else:
                result.append("\n" if ch == "\n" else " ")
                i += 1
    return "".join(result)


def count_line_kinds(source: str) -> tuple[int, int, int, int]:
    """Return (total, code, comment, blank) line counts using a simple scan."""
    lines = source.splitlines()
    total = len(lines)
    blank = 0
    comment = 0
    code = 0
    in_block = False
    for line in lines:
        stripped = line.strip()
        if not stripped:
            blank += 1
            continue
        if in_block:
            comment += 1
            if "*/" in stripped:
                in_block = False
            continue
        if stripped.startswith("//"):
            comment += 1
            continue
        if stripped.startswith("/*"):
            comment += 1
            if "*/" not in stripped[2:]:
                in_block = True
            continue
        # Code line (may also contain trailing comment; counted as code)
        code += 1
        # handle block comment starting mid-line
        # naive: if it opens a block comment that doesn't close, mark in_block
        # but ignore // and strings for this simple purpose
        # scan for /* ... */ occurrences
        tmp = stripped
        # remove string literals crudely for this check
        tmp = re.sub(r'"(?:\\.|[^"\\])*"', '""', tmp)
        tmp = re.sub(r"'(?:\\.|[^'\\])*'", "''", tmp)
        # remove line comment tail
        if "//" in tmp:
            tmp = tmp.split("//", 1)[0]
        opens = tmp.count("/*")
        closes = tmp.count("*/")
        if opens > closes:
            in_block = True
    return total, code, comment, blank


# -----------------------------
# Metric extraction
# -----------------------------

CLASS_RE = re.compile(
    r"\b(?:public|protected|private|static|final|abstract|sealed|non-sealed|strictfp)?\s*"
    r"\b(?:class|interface|enum|record)\s+[A-Za-z_]\w*"
)

IMPORT_RE = re.compile(r"^\s*import\s+[\w.*]+\s*;", re.MULTILINE)

# Field heuristic: line-ending semicolon at class scope, looks like a type+name, not a method call/return.
# We'll apply after stripping comments/strings and only consider lines at brace depth 1.
FIELD_RE = re.compile(
    r"^\s*(?:(?:public|protected|private|static|final|transient|volatile|default)\s+)+"
    r"[\w$<>\[\],.?@\s]+\s+[A-Za-z_]\w*\s*(?:=\s*[^;]+)?\s*;"
)

# Method/constructor heuristic. Matches common declarations that open a body.
METHOD_RE = re.compile(
    r"^\s*"
    r"(?:(?:public|protected|private|static|final|abstract|synchronized|native|strictfp|default)\s+)*"
    r"(?:<[^>{};]+>\s*)?"  # generic type params
    r"(?:[\w$<>\[\],.?@]+\s+)?"
    r"([A-Za-z_]\w*)\s*"
    r"\(([^;{}]*)\)\s*"
    r"(?:throws\s+[\w$.,\s]+)?\s*"
    r"\{",
    re.MULTILINE,
)

CONTROL_KEYWORDS = ("if", "for", "while", "case", "catch")


def count_cyclomatic(text: str) -> int:
    """Compute a simple cyclomatic complexity count for a code region.

    Formula: 1 (base) + number of decision points.
    Decision points: if, for, while, case, catch, &&, ||, ? (ternary).
    """
    # keywords
    kw_count = 0
    for kw in CONTROL_KEYWORDS:
        kw_count += len(re.findall(rf"\b{kw}\b", text))
    # operators
    and_count = len(re.findall(r"&&", text))
    or_count = len(re.findall(r"\|\|", text))
    # ternary '?', but avoid things like generic wildcards are not present in stripped code;
    # also avoid '?.' which doesn't exist in Java. Just count '?'.
    ternary_count = text.count("?")
    return 1 + kw_count + and_count + or_count + ternary_count


def compute_max_nesting(stripped: str) -> int:
    max_depth = 0
    depth = 0
    for ch in stripped:
        if ch == "{":
            depth += 1
            if depth > max_depth:
                max_depth = depth
        elif ch == "}":
            depth = max(depth - 1, 0)
    return max_depth


def find_method_spans(stripped: str) -> List[tuple[int, int, str]]:
    """Return list of (start_index, end_index, name) for method/constructor bodies.

    Heuristic: find method-like declarations, then brace-match to find the end.
    """
    spans: List[tuple[int, int, str]] = []
    for m in METHOD_RE.finditer(stripped):
        name = m.group(1)
        # skip common false positives where "name" is a control keyword
        if name in {"if", "for", "while", "switch", "catch", "synchronized", "return", "new"}:
            continue
        brace_pos = stripped.find("{", m.start(), m.end() + 1)
        if brace_pos == -1:
            # should not happen given regex, but be safe
            brace_pos = m.end() - 1
        end = match_brace(stripped, brace_pos)
        if end is not None and end > brace_pos:
            spans.append((m.start(), end, name))
    # remove spans nested inside other spans (keep outermost methods; nested/local classes are rare noise)
    spans.sort(key=lambda x: (x[0], -(x[1] - x[0])))
    filtered: List[tuple[int, int, str]] = []
    last_end = -1
    for s, e, name in spans:
        if s >= last_end:
            filtered.append((s, e, name))
            last_end = e
        # else nested inside previous method - skip to avoid double counting
    return filtered


def match_brace(text: str, open_index: int) -> Optional[int]:
    """Return index of matching closing brace for '{' at open_index, or None."""
    if open_index < 0 or open_index >= len(text) or text[open_index] != "{":
        return None
    depth = 0
    for i in range(open_index, len(text)):
        ch = text[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return i
    return None


def count_code_lines_in_span(source: str, start: int, end: int) -> int:
    """Count non-blank, non-comment lines within a character span of original source."""
    snippet = source[start:end + 1]
    _, code, _, _ = count_line_kinds(snippet)
    return code


def count_fields(stripped: str) -> int:
    """Heuristic: count field-like declarations at class scope (brace depth == 1)."""
    count = 0
    depth = 0
    # evaluate line by line but track depth
    for line in stripped.splitlines():
        line_stripped = line.strip()
        # determine depth before/after this line roughly
        # check for field at current depth
        if depth == 1 and line_stripped:
            # exclude method-like lines and control structures
            if "{" in line_stripped:
                # could be method or initializer block
                pass
            elif FIELD_RE.match(line_stripped):
                # avoid miscounting method declarations without body? those end with ; but have ()
                if "(" not in line_stripped.split("=")[0]:
                    count += 1
        # update depth
        depth += line.count("{")
        depth -= line.count("}")
        if depth < 0:
            depth = 0
    return count


def compute_complexity_score(m: FileMetrics) -> float:
    """Weighted composite score. Higher = more complex / more "criticism".

    The weights are intentionally simple and transparent; tune in Phase 2.
    """
    score = 0.0
    score += m.lines_code * 0.1
    score += m.method_count * 2.0
    score += m.field_count * 0.5
    score += m.import_count * 0.3
    score += m.cyclomatic_total * 1.5
    score += m.cyclomatic_max_method * 2.0
    score += m.max_method_loc * 0.5
    score += m.max_nesting_depth * 3.0
    score += max(0, m.avg_method_loc - 20) * 0.5  # penalty for long avg methods
    # small bonus/penalty normalization for class count (multi-class files)
    score += max(0, m.class_count - 1) * 5.0
    return round(score, 2)


def analyze_source(source: str, path: str = "<memory>") -> FileMetrics:
    stripped = strip_comments_and_strings(source)
    lines_total, lines_code, lines_comment, lines_blank = count_line_kinds(source)

    import_count = len(IMPORT_RE.findall(source))
    class_count = len(CLASS_RE.findall(stripped))
    method_spans = find_method_spans(stripped)
    method_count = len(method_spans)
    field_count = count_fields(stripped)

    # Cyclomatic total over the whole stripped file (approx). We subtract nothing;
    # this gives a single file-level number.
    # But we also want per-method max. Compute per method.
    cyclomatic_total = 0
    cyclomatic_max_method = 0
    method_locs: List[int] = []

    for start, end, _name in method_spans:
        method_text = stripped[start:end + 1]
        cc = count_cyclomatic(method_text)
        cyclomatic_total += cc
        if cc > cyclomatic_max_method:
            cyclomatic_max_method = cc
        loc = count_code_lines_in_span(source, start, end)
        method_locs.append(loc)

    # If there are no methods, still give a base cyclomatic for top-level logic.
    if method_count == 0:
        cyclomatic_total = count_cyclomatic(stripped)
        cyclomatic_max_method = 0

    max_method_loc = max(method_locs) if method_locs else 0
    avg_method_loc = round(sum(method_locs) / len(method_locs), 2) if method_locs else 0.0
    max_nesting_depth = compute_max_nesting(stripped)

    metrics = FileMetrics(
        path=path,
        lines_total=lines_total,
        lines_code=lines_code,
        lines_comment=lines_comment,
        lines_blank=lines_blank,
        class_count=class_count,
        method_count=method_count,
        field_count=field_count,
        import_count=import_count,
        cyclomatic_total=cyclomatic_total,
        cyclomatic_max_method=cyclomatic_max_method,
        max_method_loc=max_method_loc,
        avg_method_loc=avg_method_loc,
        max_nesting_depth=max_nesting_depth,
        complexity_score=0.0,
    )
    metrics.complexity_score = compute_complexity_score(metrics)
    return metrics


# -----------------------------
# CLI
# -----------------------------

def collect_java_files(target: str) -> List[str]:
    if os.path.isfile(target):
        return [target]
    files: List[str] = []
    for root, _dirs, filenames in os.walk(target):
        for name in sorted(filenames):
            if name.lower().endswith(".java"):
                files.append(os.path.join(root, name))
    return sorted(files)


def analyze_path(target: str) -> List[FileMetrics]:
    files = collect_java_files(target)
    if not files:
        raise FileNotFoundError(f"No .java files found at: {target}")
    results: List[FileMetrics] = []
    for fp in files:
        with open(fp, "r", encoding="utf-8", errors="replace") as f:
            source = f.read()
        results.append(analyze_source(source, fp))
    return results


def build_summary(results: List[FileMetrics]) -> dict:
    def avg(vals: List[float]) -> float:
        return round(sum(vals) / len(vals), 2) if vals else 0.0

    scores = [r.complexity_score for r in results]
    return {
        "files_analyzed": len(results),
        "total_lines_code": sum(r.lines_code for r in results),
        "total_methods": sum(r.method_count for r in results),
        "total_cyclomatic": sum(r.cyclomatic_total for r in results),
        "avg_complexity_score": avg(scores),
        "max_complexity_score": max(scores) if scores else 0.0,
        "max_complexity_file": max(results, key=lambda r: r.complexity_score).path if results else None,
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


def render_metrics_table(results: List[FileMetrics]) -> str:
    headers = [
        "file", "code", "methods", "fields", "imports",
        "cc_total", "cc_max", "max_m_loc", "avg_m_loc", "nest", "score",
    ]
    rows: List[List[str]] = []
    for r in results:
        rows.append([
            os.path.basename(r.path) or r.path,
            str(r.lines_code),
            str(r.method_count),
            str(r.field_count),
            str(r.import_count),
            str(r.cyclomatic_total),
            str(r.cyclomatic_max_method),
            str(r.max_method_loc),
            str(r.avg_method_loc),
            str(r.max_nesting_depth),
            str(r.complexity_score),
        ])

    summary = build_summary(results)
    out = []
    out.append("Java Complexity Metrics")
    out.append("")
    out.append(_format_table(headers, rows))
    out.append("")
    out.append("Summary")
    out.append(f"- files_analyzed:      {summary['files_analyzed']}")
    out.append(f"- total_lines_code:    {summary['total_lines_code']}")
    out.append(f"- total_methods:       {summary['total_methods']}")
    out.append(f"- total_cyclomatic:    {summary['total_cyclomatic']}")
    out.append(f"- avg_complexity_score:{summary['avg_complexity_score']}")
    out.append(f"- max_complexity_score:{summary['max_complexity_score']}")
    out.append(f"- max_complexity_file: {summary['max_complexity_file']}")
    return "\n".join(out)


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Compute numeric complexity metrics for Java files.")
    parser.add_argument("path", help="Path to a .java file or a directory containing .java files")
    parser.add_argument("--pretty", action="store_true", help="Pretty-print JSON output")
    parser.add_argument("--summary-only", action="store_true", help="Output only the aggregate summary")
    parser.add_argument("--format", choices=["json", "table"], default="json", help="Output format (default: json)")
    parser.add_argument("--fail-above", type=float, default=None,
                        help="Exit with code 2 if any file's complexity_score exceeds this value")
    args = parser.parse_args(argv)

    target = args.path
    if not os.path.exists(target):
        msg = f"Path not found: {target}"
        if args.format == "json":
            print(json.dumps({"error": msg}), file=sys.stderr)
        else:
            print(f"Error: {msg}", file=sys.stderr)
        return 1

    try:
        results = analyze_path(target)
    except FileNotFoundError as e:
        if args.format == "json":
            print(json.dumps({"error": str(e)}), file=sys.stderr)
        else:
            print(f"Error: {e}", file=sys.stderr)
        return 1

    summary = build_summary(results)

    if args.format == "table":
        if args.summary_only:
            # Show a small summary table
            headers = ["files", "code_lines", "methods", "cyclomatic", "avg_score", "max_score"]
            rows = [[
                str(summary["files_analyzed"]),
                str(summary["total_lines_code"]),
                str(summary["total_methods"]),
                str(summary["total_cyclomatic"]),
                str(summary["avg_complexity_score"]),
                str(summary["max_complexity_score"]),
            ]]
            print(_format_table(headers, rows))
        else:
            print(render_metrics_table(results))
    else:
        payload = {
            "summary": summary,
            "files": [asdict(r) for r in results],
        }
        if args.summary_only:
            payload = {"summary": summary}
        indent = 2 if args.pretty else None
        print(json.dumps(payload, indent=indent, ensure_ascii=False))

    if args.fail_above is not None:
        offenders = [r for r in results if r.complexity_score > args.fail_above]
        if offenders:
            return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
