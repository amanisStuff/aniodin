# UML diagrams (PlantUML)

Planning diagrams for the SVG animation software. Validate with:

```powershell
python scripts/puml_check.py docs/uml --format table
```

## Structure

- `usecases/` — use case diagrams
  - `overview.puml` — combined overview (all roles)
  - `asset-designer.puml` — Asset Designer (character/object creation)
  - `asset-animator.puml` — Asset Animator (character/object animation)
  - `storyboard-artist.puml` — Storyboard Artist (storyboard/sections/nodes)
  - `scene-animator.puml` — Scene Animator (scene composition/export)
- `system/` — system-level diagrams
  - `components.puml` — subsystem/component split (app shell, editor modules, core services; includes undo/redo action history)
  - `domain.puml` — domain model (grouped by responsibility)
  - `class-diagram.puml` — planning class diagram (attributes/relations/method stubs)
  - `workflow.puml` — role-separated workflow
  - `activity.puml` — end-to-end activity diagram (creation/animation/storyboard/scene)
  - `sequence-shape-creation.puml` — shape creation paths (freehand curve tracing vs direct basic geometry; circle/ellipse draw-tool option)
  - `sequence-curve-rig-snapshot.puml` — curve-rig snapshot/transition animation example
  - `sequence-doll-rig-creation.puml` — Doll Rig mode (pick torso, add/drag joints, bind parts/shapes, finalize asset+rig)

## Notes
- Drawing is curve-first (not node-first) in the product UX.
- Freehand curves use sketch tracing/interpolation. Basic geometric shapes (line/rectangle/polygon) are drawn directly and are not traced.
- Circle and ellipse are both shape-library templates and options within the draw tool.
- "Nodes" in storyboard diagrams mean storyboard/section nodes, not drawing control points.
- Deformation controls are defined during Asset Creation: curve-based rig, deform box, or deform polygon (depending on asset complexity).
- Assets can be characters or objects and may be composed of sub-assets.
- Doll Rig mode builds the asset and rig together: pick a torso/body template, add joints, drag them into place, bind parts/shapes, then finalize. It produces the same Asset + Rig model as draw-then-rig.
- **Action history (not timeline)**: editor-wide `Command` + `CommandHistory` (undo/redo stacks). Every edit is `execute()`/`undo()`; high-frequency drags can `mergeWith()` into one step; `begin/endTransaction()` groups a gesture. `undo` pops undo->redo; a new edit clears redo. History is session-scoped (separate from saved project state) and distinct from `Snapshot`/`Transition` animation states.
- Asset relations are split into two disjoint families:
  - **Rig relations** own every parent-child transform: joint hierarchy + joint bindings to parts/shapes.
  - **Shape relations** are non-destructive composition only: clip/mask, layer/order, and boolean union/difference/intersect/exclude. Sources stay separate and editable; composed results are derived.
  - Shape relations never move shapes. Example: the pupil is clipped by the eye (shape relation) while the face rig moves the pupil via a joint binding.
  - Evaluation order: rig solve → shape composition (clip/boolean/layer) → scene layer → render.
- Rig joints use six anatomy types (Proko-style): hinge, pivot, ball-socket, saddle, condyloid, gliding. Joint type drives allowed axes/limits and pose controls.
