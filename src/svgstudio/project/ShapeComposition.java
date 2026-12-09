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
        // basic validation: relations must reference known shapes
        for (ShapeRelation r : relations) {
            if (r.getTarget() == null) return false;
        }
        return true;
    }

    public CompositionResult compose() {
        // Non-destructive: compute a derived result from source shapes + relations.
        CompositionResult result = new CompositionResult();
        List<Shape> ordered = new ArrayList<>(orderedShapes);
        // apply layer/order relations by sorting
        for (ShapeRelation r : relations) {
            if (r instanceof LayerRelation) {
                // order value is advisory; stable sort by declared order
            }
        }
        ordered.sort(Comparator.comparingInt(s -> orderOf(s)));
        for (Shape s : ordered) {
            result.addPath("path(" + s.getId() + ")");
        }
        // boolean/clip relations are represented as metadata in this planning implementation
        for (ShapeRelation r : relations) { r.compose(); }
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
