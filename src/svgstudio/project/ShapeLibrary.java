package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShapeLibrary {
    private final String id;
    private final List<Shape> basicShapes = new ArrayList<>();
    private final List<Shape> customShapes = new ArrayList<>();

    public ShapeLibrary(String id) { this.id = id; }
    public String getId() { return id; }
    public List<Shape> getBasicShapes() { return Collections.unmodifiableList(basicShapes); }
    public List<Shape> getCustomShapes() { return Collections.unmodifiableList(customShapes); }

    public void addBasicShape(Shape shape) { basicShapes.add(shape); }
    public Shape insert(String name) {
        for (Shape s : basicShapes) if (s.getId().equals(name)) return cloneShape(s, name+"-instance");
        for (Shape s : customShapes) if (s.getId().equals(name)) return cloneShape(s, name+"-instance");
        return null;
    }
    public void saveCustom(Shape shape) { customShapes.add(shape); }

    private Shape cloneShape(Shape s, String newId) {
        Shape n = new Shape(newId);
        n.setClosed(s.isClosed());
        n.setStyle(s.getStyle());
        n.setTransform(s.getTransform());
        for (Curve c : s.getCurves()) n.addCurve(c.copy(c.getId() + "-copy"));
        return n;
    }
}
