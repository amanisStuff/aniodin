package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ShapeComposition {
    private final List<Shape> orderedShapes = new ArrayList<>();
    private final List<ShapeRelation> relations = new ArrayList<>();

    public List<Shape> getOrderedShapes() { return Collections.unmodifiableList(orderedShapes); }
    public List<ShapeRelation> getRelations() { return Collections.unmodifiableList(relations); }

    public void addShape(Shape shape) { if (!orderedShapes.contains(shape)) orderedShapes.add(shape); }
    public void addRelation(ShapeRelation relation) { relations.add(relation); }

    public boolean validate() {
        for (ShapeRelation r : relations) {
            if (r.getTarget() == null) return false;
        }
        return true;
    }

    public CompositionResult compose() {
        CompositionResult result = new CompositionResult();
        List<Shape> ordered = new ArrayList<>(orderedShapes);
        ordered.sort(Comparator.comparingInt(this::orderOf));
        for (Shape s : ordered) {
            result.addPath(s.toPathD());
        }
        // record relation metadata for SVG export (clip/mask/boolean as defs/use)
        for (ShapeRelation r : relations) {
            r.compose();
            result.addRelation(r);
        }
        result.setOrderedShapes(ordered);
        return result;
    }

    private int orderOf(Shape s) {
        for (ShapeRelation r : relations) {
            if (r instanceof LayerRelation && ((LayerRelation) r).getTarget() == s) {
                return ((LayerRelation) r).getOrder();
            }
        }
        return orderedShapes.indexOf(s);
    }
}
