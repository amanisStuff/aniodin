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
  - `components.puml` — subsystem/component split (app shell, editor modules, core services)
  - `domain.puml` — domain model (grouped by responsibility)
  - `class-diagram.puml` — planning class diagram (attributes/relations/method stubs)
  - `workflow.puml` — role-separated workflow
  - `activity.puml` — end-to-end activity diagram (creation/animation/storyboard/scene)
  - `sequence-shape-creation.puml` — shape creation paths (freehand curve tracing vs direct basic geometry; circle/ellipse draw-tool option)
  - `sequence-curve-rig-snapshot.puml` — curve-rig snapshot/transition animation example

## Notes
- Drawing is curve-first (not node-first) in the product UX.
- Freehand curves use sketch tracing/interpolation. Basic geometric shapes (line/rectangle/polygon) are drawn directly and are not traced.
- Circle and ellipse are both shape-library templates and options within the draw tool.
- "Nodes" in storyboard diagrams mean storyboard/section nodes, not drawing control points.
- Deformation controls are defined during Asset Creation: curve-based rig, deform box, or deform polygon (depending on asset complexity).
- Assets can be characters or objects and may be composed of sub-assets.
