package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RigSolver {
    private final List<CurveDeformer> curveDeformers = new ArrayList<>();

    public List<CurveDeformer> getCurveDeformers() { return Collections.unmodifiableList(curveDeformers); }
    public void addCurveDeformer(CurveDeformer deformer) { curveDeformers.add(deformer); }

    public void solve() {
        // Planning-level: resolve joint hierarchy transforms in dependency order.
    }

    public void apply() {
        solve();
        for (CurveDeformer d : curveDeformers) d.apply();
    }
}
