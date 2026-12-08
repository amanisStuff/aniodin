# Java complexity / criticism scripts

Small v1 scripts that return **numerical complexity values** for Java source files (heuristic, no external dependencies).

## Requirements
- Python 3.10+ (tested with Python 3.12)

## 1) `java_complexity.py` — numeric metrics (JSON or table)

Analyzes a `.java` file or a directory (recursive) and prints metrics.

```powershell
python scripts/java_complexity.py path\to\File.java --pretty
python scripts/java_complexity.py path\to\src --format table
python scripts/java_complexity.py path\to\src --summary-only --format table
```

Options:
- `--format json|table` — output format (default: `json`)
- `--pretty` — formatted JSON
- `--summary-only` — aggregate summary only
- `--fail-above N` — exit code `2` if any file's `complexity_score` exceeds `N`

### Metrics returned (per file)
- `lines_total`, `lines_code`, `lines_comment`, `lines_blank`
- `class_count`, `method_count`, `field_count`, `import_count`
- `cyclomatic_total` — sum of decision points (base 1 per method + `if/for/while/case/catch/&&/||/?`)
- `cyclomatic_max_method` — highest cyclomatic complexity of any single method
- `max_method_loc`, `avg_method_loc`
- `max_nesting_depth` — deepest `{}` nesting
- `complexity_score` — weighted composite score (higher = more complex)

> Note: v1 uses heuristic parsing (not a full Java AST). It is deterministic and useful for quick feedback, but edge cases (strings/macros-like constructs, unusual formatting, nested/local classes) can skew counts slightly.

## 2) `java_critic.py` — threshold-based criticism

Runs the analyzer and compares metrics against warn/fail thresholds. Returns numeric values plus `PASS`/`WARN`/`FAIL` verdicts.

```powershell
python scripts/java_critic.py path\to\File.java --pretty
python scripts/java_critic.py path\to\src --format table
python scripts/java_critic.py path\to\src --thresholds scripts/thresholds.default.json --format table
```

Options:
- `--format json|table` — output format (default: `json`)
- `--thresholds FILE` — JSON file overriding default limits
- `--strict` — exit code `2` on WARN as well as FAIL

Exit codes: `0` = ok, `2` = threshold violation, `1` = error.

## 3) `puml_check.py` — PlantUML (.puml) diagram checks

Validates `.puml` files and returns numeric pass/fail results.

Always-on checks (no external deps):
- file readable and non-empty
- contains `@startuml` and `@enduml`

Optional render/syntax smoke test (established PlantUML validation):
- provide `--plantuml-jar <path>` or set `PLANTUML_JAR`
- runs `java -jar plantuml.jar -tsvg ...` per diagram and checks exit code/output

```powershell
python scripts/puml_check.py docs/uml --format table
python scripts/puml_check.py docs/uml --plantuml-jar C:\tools\plantuml.jar --format table
```

Exit codes: `0` = all passed, `2` = one or more failures, `1` = error.

## Threshold config
See `scripts/thresholds.default.json`. Each metric has `warn` and `fail` numeric upper limits.

## Example

```powershell
python scripts/java_complexity.py scripts/examples/Sample.java --pretty
python scripts/java_critic.py scripts/examples/Sample.java --pretty
python scripts/puml_check.py scripts/examples --format table
```
