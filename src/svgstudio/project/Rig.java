package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Rig implements Deformer {
    private final RigDefinition definition = new RigDefinition();
    private final RigSolver solver = new RigSolver();

    public RigDefinition getDefinition() { return definition; }
    public RigSolver getSolver() { return solver; }

    @Override
    public void apply() {
        solver.apply();
        for (JointBinding b : definition.getBindings()) b.apply();
    }

    @Override
    public List<Joint> getControls() {
        return Collections.unmodifiableList(definition.getJoints());
    }
}
