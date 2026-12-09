package svgstudio.project;

import java.util.ArrayList;
import java.util.List;

public class DeformPolygon implements Deformer {
    private final List<double[]> vertices = new ArrayList<>();
    public List<double[]> getVertices() { return vertices; }
    public void addVertex(double x, double y) { vertices.add(new double[]{x,y}); }
    @Override public void apply() { /* planning-level polygon cage deformation */ }
    @Override public Object getControls() { return vertices; }
}
