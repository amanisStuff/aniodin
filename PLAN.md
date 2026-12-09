# SVG Animation Software — Plan

## Product vision
An SVG animation software split into 3 parts:

1. **Asset creation (characters & objects)** — draw/build animatable assets (characters, props, objects).
2. **Asset animation (characters & objects)** — animate assets (rig/pose/motion over time).
3. **Scene animation** — compose animated assets/objects into scenes with storyboard and playback.

**Defining quality:** as far as the user knows, drawing is done with **curves** (not nodes). Internally the system may represent curves with control points, but the primary user mental model and interaction is curve-first.

## Studio roles (separated)
- **Asset Designer** (character/prop designer) — asset creation (curves, parts, style, rig/deformers/pivots, save animatable asset).
- **Asset Animator** — asset animation (pose, snapshots, transitions, motion, preview).
- **Storyboard Artist** — storyboard/sections/nodes for scene planning.
- **Scene Animator** — scene composition, placement, snapshots/transitions/camera/layers, playback, export.

## Design principles
- Curve-first UX: direct manipulation of curves; node/control-point editing is secondary/hidden.
- Tracing is for freehand curves only. Basic geometric shapes (line/rectangle/polygon) are direct parametric geometry, not traced/interpolated.
- Circle and ellipse are both shape-library templates and options within the draw tool.
- SVG-native output/assets where practical.
- Clear separation between the 3 parts (creation / character animation / scene animation).
- Assets are reusable and composable: an asset can be composed of different sub-assets (characters/objects/props).
- Numerical, deterministic tooling for code quality ("criticism" scripts).

## UI layout (initial concept)
Reference: `layout.svg` (1366x768 mock; colors are placeholders).

- **Left toolbar** (full height): tool strip.
- **Main canvas** (center): primary workspace.
- **Bottom bar (over canvas/workspace)**: snapshot timeline/strip (PowerPoint-inspired snapshots).
- **Narrow right strip (beside canvas)**: layers panel.
- **Right-side top panel**: tool options.
- **Right-side bottom panel**: shape library (basic geometric shapes + custom shapes; circle/ellipse are also draw-tool options).

## Suggested architecture (high level)
- **Core / Model**: SVG document model, curve primitives, connected curves forming shapes, stroke/fill, layers/groups, project asset library (import/export supported), shape library (basic geometric + custom shapes).
- **Asset Creation**: freehand curve tool (sketch -> traced/interpolated Bezier), direct basic-shape tools (line/rectangle/polygon; no tracing), circle/ellipse (shape-library template and draw-tool option), create shapes, compose shapes non-destructively via a common ShapeRelation interface (clip/mask, layer/order, boolean union/difference/intersect/exclude) keeping sources editable, parts/layers, deformation controls (curve-based rig, deform box, or deform polygon depending on asset) where the rig owns all parent-child transforms, save to reusable animatable asset in the project asset library (character or object).
- **Doll Rig mode (inside Asset Creation)**: simultaneous asset + rig authoring using doll-making logic. Start from a torso/body template, add joints to a part, drag joints into place, bind/draw parts and shapes around the joints, preview deformation, then finalize the draft into an animatable asset with its rig already attached. This is an alternative to drawing shapes first and rigging afterward; both paths produce the same Asset + Rig model.
- **Asset Animation**: pose existing rig/controls, create snapshots (PowerPoint-inspired states), define transitions, interpolation/preview/reuse (rig/controls defined in creation; animation consumes them). No complex playhead timeline.
- **Scene Animation**: storyboard (sections + nodes + notes/comments), stage/camera, scene snapshots/transitions, import/place animated assets, layering, playback/export.
- **Rendering/Export**: SVG/SMIL/CSS/frames/video pipeline (decision TBD).
- **App Shell**: UI, tool state, project files, undo/redo (action history).

## Applied design patterns
Chosen where they reduce coupling or make editing behavior testable — not applied wholesale.

- **Builder** — `DollRigBuilder` assembles the draft Asset + Rig; `build()` returns the finished pair, keeping assembly out of the domain model.
- **Command + CommandHistory** — editor-wide action history (not the snapshot/timeline). Every user edit is a `Command` (`execute`/`undo`, optional `mergeWith` for drag coalescing). `EditorSession` dispatches to `CommandHistory` (undo/redo stacks; `begin/endTransaction` groups steps into one undo). Doll-rig edits are `RigCommand`s (`Add/Move/SetJointType/BindTarget`); the same mechanism applies to shape/composition/scene edits. `Snapshot` remains a Memento for animation states, separate from undo.
- **Strategy + Factory Method** — `JointMotion` is implemented by the six anatomy joint behaviors; `JointMotionFactory` maps `JointType` to a strategy, avoiding a switch/if ladder in pose code.
- **Observer** — `RigChangeListener` lets preview/inspector react to rig changes without the builder knowing about UI panels.
- **Memento** — `Snapshot.capture()/restore()` stores and restores poses; `AssetAnimation` acts as caretaker.
- **Composite** — the Asset → sub-assets/parts/shapes tree is handled uniformly.
- **Mediator** — `ShapeComposition` owns shape order and composition relations, so shapes do not reference each other directly.
- **Facade** — `Project` fronts libraries, scenes, and document lifecycle.
- **Data-driven operations** — boolean ops use a `BooleanOp` enum instead of four near-identical classes; joint behavior still uses Strategy because it carries real per-type math.

Deliberately not added yet: Abstract Factory, Visitor, and Decorator. They would add indirection before a second concrete use case exists.

Patterns are marked with UML stereotypes (`<<Builder>>`, `<<Command>>`, `<<Strategy>>`, `<<Observer>>`, `<<Memento>>`, etc.) in `docs/uml/system/class-diagram.puml`.

## UML diagrams (PlantUML / `.puml`)
Store diagrams as `.puml` files under `docs/uml/`.

Structure:
- `docs/uml/usecases/` — use case diagrams (per role + overview)
- `docs/uml/system/` — system diagrams (components, domain, workflow)

Planned diagrams:
- `docs/uml/usecases/overview.puml` — combined actor/use-case overview across all roles.
- `docs/uml/usecases/asset-designer.puml` — Asset Designer use cases (character/object creation).
- `docs/uml/usecases/asset-animator.puml` — Asset Animator use cases (character/object animation).
- `docs/uml/usecases/storyboard-artist.puml` — Storyboard Artist use cases (storyboard).
- `docs/uml/usecases/scene-animator.puml` — Scene Animator use cases (scene composition/export).
- `docs/uml/system/components.puml` — subsystem/component split (app shell, editor modules, core services).
- `docs/uml/system/domain.puml` — core domain model grouped by responsibility (project/assets, animation snapshots/transitions, scene/storyboard).
- `docs/uml/system/class-diagram.puml` — planning class diagram (attributes/relations/method stubs).
- `docs/uml/system/workflow.puml` — role-separated workflow across the 3 parts.
- `docs/uml/system/activity.puml` — end-to-end activity diagram (decisions/loops across asset creation, animation, storyboard, scene).
- `docs/uml/system/sequence-shape-creation.puml` — sequence for shape creation paths (freehand curve tracing vs direct basic geometry; circle/ellipse as template or draw-tool option).
- `docs/uml/system/sequence-curve-rig-snapshot.puml` — sequence for curve-based rig animation (redraw arm curve in snapshots + transition interpolation).
- `docs/uml/system/sequence-doll-rig-creation.puml` — sequence for Doll Rig mode (pick torso, add/drag joints, bind parts, preview, finalize asset+rig).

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
- Prototype character creation first, supporting freehand curve tracing, direct basic-shape tools, and circle/ellipse draw-tool options.
- Prototype Doll Rig mode (pick torso, add/drag joints, bind parts) as the simultaneous asset+rig path.
- Prototype non-destructive shape composition (clip/layer/boolean) and confirm source-editability plus live recompute.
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
- **What to keep:** the curve-first drawing idea (sketch -> fitted Bezier/brushpath) for the freehand curve tool; do not route basic geometric shapes through tracing.

## Curve tracing (freehand curve tool; replicate from animathor)
The animathor curve-tracing feel is a must-keep behavior (reference: `animathor/src/bezier.py`, `animathor/README.md`).

This pipeline applies to the freehand curve tool only. Basic geometric shapes (line/rectangle/polygon) are created directly from tool parameters; circle/ellipse use analytic geometry. No smoothing/simplification/fitting is applied to those shapes.

Pipeline to replicate:
1. **Capture sketch** — sample pointer movement while drawing (raw points).
2. **Clean input** — drop near-duplicate points; smooth slightly (endpoint-preserving neighbor averaging, small iteration count) to reduce jitter.
3. **Simplify** — Ramer–Douglas–Peucker (RDP) to reduce points while preserving shape (`simplify_epsilon`).
4. **Fit cubic Beziers** — convert simplified sketch into cubic Bezier segments.
   - Default/"fit" mode: least-squares fit control points per segment against smoothed samples for closer replication of the drawn stroke.
   - Preserve segment endpoints as nodes; enforce smooth/symmetric internal joins.
   - Support `max_points` limit by increasing epsilon, then subsampling if needed.
   - Keep fallback modes available as needed (`catmull-rom` heuristic, `single` cubic fit).
5. **Result** — a brushpath/path made of cubic Bezier segments (SVG-friendly), ready for rendering/editing/animation.

New-version note: keep this tracing quality/feel, but implement it behind a clean interface (pure function/module, tested with numeric/visual cases) rather than copying animathor's surrounding architecture.

## Open decisions
- Implementation stack (Java/JavaFX, web/Electron, etc.).
- Shape creation modes — **decision:** freehand curve tool traces/interpolates sketches into Bezier curves; basic geometric shapes (line/rectangle/polygon) are drawn directly (no tracing); circle/ellipse are both shape-library templates and draw-tool options. Custom shape-library items may still be curve-derived.
- Animation model (SMIL, CSS animations, JS-driven, baked frames) and how snapshot/transition animations map to export.
- How "curve-first, not nodes" maps to editing (Bezier under the hood, but hidden).
- Asset relations — **decision:** two disjoint families. **Rig relations** own every parent-child transform (joint hierarchy + joint bindings to parts/shapes). **Shape relations** are non-destructive composition only: clip/mask, layer/order, and boolean union/difference/intersect/exclude. Shape relations never move shapes; sources stay editable and composed results are derived. Example: the pupil is clipped by the eye (shape relation) while the face rig moves the pupil via a joint binding. Evaluation order is rig solve → shape composition (clip/boolean/layer) → scene layer → render.
- Deformation/rigging approach — **decision:** deformation controls are defined in Asset Creation; Asset Animation poses/animates them. Options depend on asset complexity: curve-based rig (complex/character), deform box or deform polygon (simple assets, e.g. grass). All deformers implement a common Deformer interface/contract. Curve-based rig must use the curve system to stay consistent with curve-first identity.
- Rigging workflow — **decision:** two entry paths into the same Asset + Rig model: (a) draw shapes then define deformation controls; (b) **Doll Rig mode** that builds the asset and rig together. Doll mode starts from a torso/body template, supports adding joints to parts and dragging joints into place, then binds parts to joints and previews deformation before finalizing. Joint placement/hierarchy is authored once and shared by both paths.
- Storyboard node semantics (what a "node" on a storyboard section represents: beat, note, camera cue, attachment, etc.).
- What to reuse conceptually from `animathor/` (curve fitting, SVG path model) vs. rebuild from scratch.