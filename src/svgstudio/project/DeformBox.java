package svgstudio.project;

public class DeformBox implements Deformer {
    private double x; private double y; private double width; private double height;
    private double rotation;
    public DeformBox(double x, double y, double width, double height) { this.x=x; this.y=y; this.width=width; this.height=height; }
    @Override public void apply() { /* planning-level affine box deformation */ }
    @Override public Object getControls() { return new double[]{x,y,width,height,rotation}; }
}
