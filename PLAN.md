# Aniodin / Java Code Criticism Tool — Plan

## Goal
Build a small, reliable tool that "criticizes" Java code by computing objective numeric metrics per class. The output should be machine-readable so it can be used in scripts, CI, or later UI layers.

## Phase 1 (this step): Complexity scoring scripts
**Deliverable:** scripts that analyze a Java source file and return numerical complexity values.

### Metrics (per file / class)
| Metric | What it measures | How |
|---|---|---:|
| `lines_total` | File size | Total line count |
| `lines_code` | Code size | Non-blank, non-comment lines (heuristic) |
| `lines_comment` | Documentation/comment volume | Comment lines (heuristic) |
| `class_count` | Classes/interfaces/enums in file | Declaration matches |
| `method_count` | Behavioral surface area | Method + constructor declarations |
| `field_count` | State surface area | Field declarations |
| `import_count` | Coupling proxy | `import` statements |
| `cyclomatic_total` | Total decision complexity | +1 base + branch tokens (`if`, `for`, `while`, `case`, `catch`, `&&`, `||`, `?`, ternary) |
| `cyclomatic_max_method` | Worst-method complexity | Max cyclomatic per method (heuristic) |
| `max_method_loc` | Long-method smell | Largest method body (code lines) |
| `avg_method_loc` | Method size tendency | Average method body size |
| `max_nesting_depth` | Structural complexity | Deepest brace/control nesting |
| `complexity_score` | Single summary number | Weighted composite (see script) |

### Output
- JSON to stdout (default) so other tools can consume it.
- Exit code 0 on success, non-zero on bad input.
- Supports a single `.java` file or a directory (recursive).

### Limitations (v1)
- Heuristic text/brace parsing, not a full Java AST. Good for fast feedback; may miscount edge cases (strings containing braces/keywords, nested classes, lambdas).
- Per-file numbers; nested inner classes are counted inside the file totals.

## Phase 2: Criticism rules & thresholds
- Add `thresholds.json` (configurable limits per metric).
- Script returns per-metric PASS/WARN/FAIL and an overall numeric grade.
- Compare two reports (before/after) to show regression.

## Phase 3: Workflow integration
- Run on changed files (git diff) when/if repo is initialized.
- CI hook / pre-commit check.
- Optional HTML/Markdown report.

## Phase 4: Better accuracy
- Replace heuristics with a real parser (JavaParser / tree-sitter) for exact method/class boundaries and cyclomatic complexity.
- Per-class breakdown (not just per-file).

## Design principles
- Numerical, deterministic output.
- No external dependencies required for v1 (standard library only).
- Small scripts, easy to run on Windows.
- Honest about heuristic limitations.
