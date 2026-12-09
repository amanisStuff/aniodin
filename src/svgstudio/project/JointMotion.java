package svgstudio.project;

public interface JointMotion {
    String axes();
    JointPose clamp(JointPose pose);
}
