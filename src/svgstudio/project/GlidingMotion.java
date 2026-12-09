package svgstudio.project;

public class GlidingMotion implements JointMotion {
    @Override public String axes() { return "translation"; }
    @Override public JointPose clamp(JointPose pose) { return pose.copy(); }
}
