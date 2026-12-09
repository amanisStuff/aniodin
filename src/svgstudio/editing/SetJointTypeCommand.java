package svgstudio.editing;

import svgstudio.project.Joint;
import svgstudio.project.JointType;

public class SetJointTypeCommand implements RigCommand {
    private final Joint joint;
    private final JointType newType;
    private JointType oldType;
    private boolean captured;

    public SetJointTypeCommand(Joint joint, JointType newType) { this.joint = joint; this.newType = newType; }
    @Override public String label() { return "Set joint type"; }
    @Override public void execute() {
        if (!captured) { oldType = joint.getType(); captured = true; }
        joint.setType(newType);
    }
    @Override public void undo() { if (oldType != null) joint.setType(oldType); }
}
