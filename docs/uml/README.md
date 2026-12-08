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
  - `workflow.puml` — role-separated workflow
  - `sequence-curve-rig-snapshot.puml` — curve-rig snapshot/transition animation example

## Notes
- Drawing is curve-first (not node-first) in the product UX.
- "Nodes" in storyboard diagrams mean storyboard/section nodes, not drawing control points.
- Rig is curve-based and defined during Asset Creation.
- Assets can be characters or objects and may be composed of sub-assets.
