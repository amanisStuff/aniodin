package svgstudio.editing;

import svgstudio.project.Joint;
import svgstudio.project.RigDefinition;

public class AddJointCommand implements RigCommand {
    private final RigDefinition rig;
    private final Joint joint;
    private boolean executed;

    public AddJointCommand(RigDefinition rig, Joint joint) { this.rig = rig; this.joint = joint; }
    @Override public String label() { return "Add joint"; }
    @Override public void execute() {
        if (!executed) {
            rig.addJoint(joint);
            executed = true;
        } else {
            // redo
            rig.addJoint(joint);
        }
    }
    @Override public void undo() { rig.removeJoint(joint); }
}
