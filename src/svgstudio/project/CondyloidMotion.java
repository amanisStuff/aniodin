package svgstudio.project;

public class CondyloidMotion implements JointMotion {
    @Override public String axes() { return "2-axes"; }
    @Override public JointPose clamp(JointPose pose) { return pose.copy(); }
}
