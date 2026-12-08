# SVG Animation Software — Plan

## Product vision
An SVG animation software split into 3 parts:

1. **Asset creation (characters & objects)** — draw/build animatable assets (characters, props, objects).
2. **Asset animation (characters & objects)** — animate assets (rig/pose/motion over time).
3. **Scene animation** — compose animated assets/objects into scenes with storyboard and playback.

**Defining quality:** as far as the user knows, drawing is done with **curves** (not nodes). Internally the system may represent curves with control points, but the primary user mental model and interaction is curve-first.

## Studio roles (separated)
- **Asset Designer** (character/prop designer) — asset creation (curves, parts, style, rig/deformers/pivots, save animatable asset).
- **Asset Animator** — asset animation (pose, keyframes, motion, preview).
- **Storyboard Artist** — storyboard/sections/nodes for scene planning.
- **Scene Animator** — scene composition, placement, timeline/camera/layers, playback, export.

## Design principles
- Curve-first UX: direct manipulation of curves; node/control-point editing is secondary/hidden.
- SVG-native output/assets where practical.
- Clear separation between the 3 parts (creation / character animation / scene animation).
- Numerical, deterministic tooling for code quality ("criticism" scripts).

## Suggested architecture (high level)
- **Core / Model**: SVG document model, curve primitives, stroke/fill, layers/groups.
- **Asset Creation**: curve drawing/editing tools, shapes, parts, rig/deformers/pivots, export to reusable animatable asset (character or object).
- **Asset Animation**: pose existing rig/controls, timeline, keyframes, interpolation, motion preview/reuse (rig/controls defined in creation; animation consumes them).
- **Scene Animation**: storyboard (sections + nodes), stage/camera, scene timeline, import/place animated assets, layering, playback/export.
- **Rendering/Export**: SVG/SMIL/CSS/frames/video pipeline (decision TBD).
- **App Shell**: UI, tool state, project files, undo/redo.

## UML diagrams (PlantUML / `.puml`)
Store diagrams as `.puml` files under `docs/uml/`.

Planned diagrams:
- `docs/uml/usecase.puml` — combined actor/use-case overview across all roles.
- `docs/uml/usecase-asset-designer.puml` — Asset Designer use cases (character/object creation).
- `docs/uml/usecase-asset-animator.puml` — Asset Animator use cases (character/object animation).
- `docs/uml/usecase-storyboard-artist.puml` — Storyboard Artist use cases (storyboard).
- `docs/uml/usecase-scene-animator.puml` — Scene Animator use cases (scene composition/export).
- `docs/uml/components.puml` — high-level component split (creation/animation/scene/core).
- `docs/uml/domain.puml` — core domain model (project, animatable asset, curve, timeline, keyframe, scene, storyboard).
- `docs/uml/workflow.puml` — role-separated workflow across the 3 parts.

**Established "tests" for PlantUML:**
- Render/syntax smoke test via PlantUML CLI (`java -jar plantuml.jar -tsvg ...` / `-checksyntax` when available). Common CI/pre-commit gate.
- No standard unit-test framework for UML semantics; semantic consistency checks are custom.

**In this repo:** `scripts/puml_check.py` validates `.puml` files (static `@startuml/@enduml` checks always; optional PlantUML render smoke test when `plantuml.jar` is available).

## Phase 1 (foundation, current)
**Deliverables:**
- Code criticism scripts that return numerical complexity values for Java classes.
- UML validation script for `.puml` diagrams.
- Initial plan + starter UML diagrams.

### Java complexity scripts
- `scripts/java_complexity.py` — numeric metrics per `.java` file (JSON/table).
- `scripts/java_critic.py` — threshold-based PASS/WARN/FAIL criticism (JSON/table).
- `scripts/thresholds.default.json` — configurable limits.

Metrics: `lines_total`, `lines_code`, `lines_comment`, `lines_blank`, `class_count`, `method_count`, `field_count`, `import_count`, `cyclomatic_total`, `cyclomatic_max_method`, `max_method_loc`, `avg_method_loc`, `max_nesting_depth`, `complexity_score`.

## Phase 2: Quality gates
- Tune thresholds/score weights per project.
- Before/after complexity comparison (regression detection).
- CI/pre-commit checks for Java + `.puml` validation.

## Phase 3: Product prototyping
- Decide runtime/platform (desktop/web) and language stack.
- Define SVG curve model and curve-first editing interactions.
- Prototype character creation (curve drawing) first.
- Define file/project format.

## Phase 4: Accuracy / integration
- Replace heuristic Java parsing with a real parser (JavaParser/tree-sitter) if Java remains part of the stack.
- Add semantic UML consistency checks (custom scripts).
- Add render/export tests for SVG animation outputs.

## Lessons from `animathor/` (old project, failed)
Reference only; do not copy its architecture forward blindly.

Observed signals (from `animathor/README.md`, `animathor/docs/ARCHITECTURE.md`, `animathor/BUG_REPORT.md`):
- **Dual state / sync drift:** typed `AppState` existed alongside legacy `ctx`/locals bridges; panel mutations were reverted by stale frame sync (RESP-01). New version should have one source of truth for UI/app state.
- **Small logic errors caused wide UI failure:** a duplicated `tool_mode == "draw"` branch made many panel controls silently no-op. Keep handlers small and covered by tests.
- **Architecture drift:** docs claimed clean MVC boundaries, but code had leaky imports and migration debt. Keep boundaries real and enforceable.
- **Vocabulary/refactor overhead:** large rename/ubiquitous-language effort (many big docs) while core interaction bugs remained. Stabilize core behavior first; name things consistently but avoid process-heavy churn.
- **Repo hygiene:** broken/scratch files in root (`app_broken_wave.py`, `_fix_panel.py`, test output files). Keep experiments in branches/scratch areas, not main paths.
- **What to keep:** the curve-first drawing idea (sketch -> fitted Bezier/brushpath) is relevant to the new product vision and worth reusing as a concept, with simpler implementation.

## Open decisions
- Implementation stack (Java/JavaFX, web/Electron, etc.).
- Animation model (SMIL, CSS animations, JS-driven, baked frames).
- How "curve-first, not nodes" maps to editing (Bezier under the hood, but hidden).
- Character rigging approach (bones, mesh deformation, path morphing, pivots/groups) — **decision:** rig/deformers/pivots are defined in Character Creation; Character Animation poses/animates the rig.
- Storyboard node semantics (what a "node" on a storyboard section represents: beat, note, camera cue, attachment, etc.).
- What to reuse conceptually from `animathor/` (curve fitting, SVG path model) vs. rebuild from scratch.