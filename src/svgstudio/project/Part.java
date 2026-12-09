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
    public void addShape(Shape shape) { if (shape != null && !shapes.contains(shape)) shapes.add(shape); }
    public void insertShape(int index, Shape shape) {
        if (shape == null) return;
        shapes.remove(shape);
        if (index < 0 || index > shapes.size()) shapes.add(shape); else shapes.add(index, shape);
    }
    public void removeShape(Shape shape) { shapes.remove(shape); }

    public Style getStyle() { return style; }
    public void setStyle(Style style) { this.style = style; }

    public ShapeComposition getComposition() { return composition; }
    public void setComposition(ShapeComposition composition) { this.composition = composition; }

    public String toSvgFragment(String indent) {
        String pad = indent == null ? "" : indent;
        StringBuilder sb = new StringBuilder();
        sb.append(pad).append("<g id=\"part-").append(esc(id)).append("\" data-name=\"").append(esc(name)).append("\">\n");
        if (composition != null) {
            sb.append(composition.compose().toSvgFragment(pad + "  "));
        } else {
            for (Shape s : shapes) {
                sb.append(pad).append("  ").append(s.toSvgPathElement()).append("\n");
            }
        }
        sb.append(pad).append("</g>\n");
        return sb.toString();
    }

    private static String esc(String s){ return s==null?"":s.replace("&","&amp;").replace("\"","&quot;").replace("<","&lt;").replace(">","&gt;"); }

    @Override
    public Object worldTransform() {
        return "part-transform:" + id;
    }
}
