package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Part implements RigTarget {
    private final String id;
    private String name;
    private final List<Shape> shapes = new ArrayList<>();
    private Style style;
    private ShapeComposition composition;

    public Part(String id, String name) { this.id = id; this.name = name; }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Shape> getShapes() { return Collections.unmodifiableList(shapes); }
    public void addShape(Shape shape) { shapes.add(shape); }

    public Style getStyle() { return style; }
    public void setStyle(Style style) { this.style = style; }

    public ShapeComposition getComposition() { return composition; }
    public void setComposition(ShapeComposition composition) { this.composition = composition; }

    @Override
    public Object worldTransform() {
        return "part-transform:" + id;
    }
}
