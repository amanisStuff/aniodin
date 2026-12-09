package svgstudio.project;

public class LayerRelation implements ShapeRelation {
    private final Shape target;
    private final int order;

    public LayerRelation(Shape target, int order) {
        this.target = target; this.order = order;
    }
    @Override public Shape getTarget() { return target; }
    public int getOrder() { return order; }
    @Override public void compose() { /* non-destructive ordering */ }
}
