path = r'src/svgstudio/app/SwingApp.java'
s = open(path, encoding='utf-8').read()
old = """    private void deleteSelectedShape() {
        int idx = layerList.getSelectedIndex();
        if (idx < 0 || idx >= part.getShapes().size()) return;
        svgstudio.project.Shape s = part.getShapes().get(idx);
        // remove via command-like direct edit (simple): use undoable command wrapper
        session.dispatch(new AddShapeCommand(part, s) {
            // This is a bit hacky; better to have RemoveShapeCommand. But keep simple.
        });
        // The above re-adds; instead do direct remove + clear history note. Simpler: direct remove.
        // Undo the accidental add we just did:
        session.undo();
        // Now actually remove (non-command for simplicity) by rebuilding list
        part.removeShape(s);
        refreshAll();
    }"""
new = """    private void deleteSelectedShape() {
        int idx = layerList.getSelectedIndex();
        if (idx < 0 || idx >= part.getShapes().size()) return;
        svgstudio.project.Shape s = part.getShapes().get(idx);
        session.dispatch(new svgstudio.editing.RemoveShapeCommand(part, s));
        refreshAll();
    }"""
if old not in s:
    print('NOT FOUND')
    # debug
    import sys; sys.exit(1)
open(path,'w',encoding='utf-8').write(s.replace(old,new))
print('ok')
