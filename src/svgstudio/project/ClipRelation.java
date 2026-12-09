package svgstudio.project;

public class ClipRelation implements ShapeRelation {
    private final Shape target;
    private final Shape clipper;
    private final String mode; // mask

    public ClipRelation(Shape target, Shape clipper) {
        this(target, clipper, "mask");
    }
    public ClipRelation(Shape target, Shape clipper, String mode) {
        this.target = target; this.clipper = clipper; this.mode = mode;
    }
    @Override public Shape getTarget() { return target; }
    public Shape getClipper() { return clipper; }
    public String getMode() { return mode; }
    @Override public void compose() { /* non-destructive: evaluated by ShapeComposition */ }
}
