package svgstudio.project;

public class JointBinding {
    private final Joint joint;
    private final RigTarget target;
    private final double offsetX;
    private final double offsetY;
    private final boolean inheritRotation;

    public JointBinding(Joint joint, RigTarget target, double offsetX, double offsetY, boolean inheritRotation) {
        this.joint = joint; this.target = target; this.offsetX = offsetX; this.offsetY = offsetY; this.inheritRotation = inheritRotation;
    }
    public Joint getJoint() { return joint; }
    public RigTarget getTarget() { return target; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public boolean isInheritRotation() { return inheritRotation; }

    public void apply() {
        // Planning-level: binding means target follows joint world transform.
        // Actual matrix composition happens in RigSolver.
    }
}
