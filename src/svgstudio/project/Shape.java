package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Shape implements RigTarget {
    private final String id;
    private boolean closed;
    private final List<Curve> curves = new ArrayList<>();

    public Shape(String id) { this.id = id; }

    public String getId() { return id; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    public List<Curve> getCurves() { return Collections.unmodifiableList(curves); }
    public void addCurve(Curve curve) { curves.add(curve); }

    @Override
    public Object worldTransform() {
        // placeholder for rig-applied transform; real impl would return matrix/pose
        return "shape-transform:" + id;
    }
}
