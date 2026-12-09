package svgstudio.project;

public class HingeMotion implements JointMotion {
    @Override public String axes() { return "1-axis-rotate"; }
    @Override public JointPose clamp(JointPose pose) {
        JointPose p = pose.copy();
        if (p.getRotation() > 150) p.setRotation(150);
        if (p.getRotation() < -10) p.setRotation(-10);
        return p;
    }
}
