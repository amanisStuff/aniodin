package svgstudio.project;

public class PivotMotion implements JointMotion {
    @Override public String axes() { return "1-axis-twist"; }
    @Override public JointPose clamp(JointPose pose) {
        JointPose p = pose.copy();
        if (p.getRotation() > 90) p.setRotation(90);
        if (p.getRotation() < -90) p.setRotation(-90);
        return p;
    }
}
