package svgstudio.editing;

import svgstudio.project.Joint;
import svgstudio.project.JointBinding;
import svgstudio.project.RigDefinition;
import svgstudio.project.RigTarget;

public class BindTargetCommand implements RigCommand {
    private final RigDefinition rig;
    private final JointBinding binding;

    public BindTargetCommand(RigDefinition rig, Joint joint, RigTarget target) {
        this.rig = rig;
        this.binding = new JointBinding(joint, target, 0, 0, true);
    }
    @Override public String label() { return "Bind target"; }
    @Override public void execute() { rig.addBinding(binding); }
    @Override public void undo() { rig.removeBinding(binding); }
}
