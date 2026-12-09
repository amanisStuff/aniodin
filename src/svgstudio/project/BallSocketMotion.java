package svgstudio.project;

public class BallSocketMotion implements JointMotion {
    @Override public String axes() { return "3-axes"; }
    @Override public JointPose clamp(JointPose pose) { return pose.copy(); }
}
