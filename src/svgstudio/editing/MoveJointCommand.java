package svgstudio.editing;

import svgstudio.project.Joint;

public class MoveJointCommand implements RigCommand {
    private final Joint joint;
    private final double newX;
    private final double newY;
    private double oldX;
    private double oldY;
    private boolean captured;

    public MoveJointCommand(Joint joint, double newX, double newY) {
        this.joint = joint; this.newX = newX; this.newY = newY;
    }
    @Override public String label() { return "Move joint"; }
    @Override public void execute() {
        if (!captured) { oldX = joint.getX(); oldY = joint.getY(); captured = true; }
        joint.move(newX, newY);
    }
    @Override public void undo() { joint.move(oldX, oldY); }
    @Override public boolean mergeWith(Command next) {
        if (!(next instanceof MoveJointCommand)) return false;
        MoveJointCommand n = (MoveJointCommand) next;
        if (n.joint != this.joint) return false;
        // merge by keeping old position and taking new target; caller pushes merged command pattern alternatively
        // For simplicity: not merging in-place; history handles by push semantics.
        return false;
    }
}
