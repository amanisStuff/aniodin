package svgstudio.project;

import svgstudio.editing.AddJointCommand;
import svgstudio.editing.BindTargetCommand;
import svgstudio.editing.EditorSession;
import svgstudio.editing.MoveJointCommand;
import svgstudio.editing.SetJointTypeCommand;
import java.util.ArrayList;
import java.util.List;

public class DollRigBuilder implements AssetBuilder {
    private final EditorSession session;
    private Asset draftAsset;
    private Rig draftRig;
    private Joint activeJoint;
    private final List<RigChangeListener> listeners = new ArrayList<>();

    public DollRigBuilder(EditorSession session) {
        this.session = session;
    }

    public void addListener(RigChangeListener listener) { listeners.add(listener); }
    private void notify(String event) { for (RigChangeListener l : listeners) l.onRigChanged(event); }

    @Override
    public void pickTorso(DollTemplate template) {
        this.draftAsset = template.instantiate();
        this.draftRig = new Rig();
        this.draftAsset.setDeformer(draftRig);
        // seed joints from template presets as guidance
        int i = 0;
        for (JointType t : template.getJointPresets()) {
            Joint j = new Joint("preset-" + (++i), t);
            draftRig.getDefinition().addJoint(j);
        }
        notify("torso-picked");
    }

    @Override
    public Joint addJoint(Part part) {
        if (draftRig == null) throw new IllegalStateException("Pick torso first");
        String id = "joint-" + (draftRig.getDefinition().getJoints().size() + 1);
        Joint joint = new Joint(id, JointType.HINGE);
        session.dispatch(new AddJointCommand(draftRig.getDefinition(), joint));
        this.activeJoint = joint;
        if (part != null && draftAsset != null && !draftAsset.getParts().contains(part)) {
            draftAsset.addPart(part);
        }
        notify("joint-added:" + id);
        return joint;
    }

    public void setJointType(Joint joint, JointType type) {
        session.dispatch(new SetJointTypeCommand(joint, type));
        notify("joint-type:" + joint.getId());
    }

    @Override
    public void moveJoint(Joint joint, double x, double y) {
        session.dispatch(new MoveJointCommand(joint, x, y));
        this.activeJoint = joint;
        notify("joint-moved:" + joint.getId());
    }

    @Override
    public void bindTarget(RigTarget target, Joint joint) {
        session.dispatch(new BindTargetCommand(draftRig.getDefinition(), joint, target));
        notify("target-bound:" + joint.getId());
    }

    public void previewPose() {
        if (draftRig != null) {
            draftRig.apply();
            notify("preview");
        }
    }

    @Override
    public Asset build() {
        if (draftAsset == null || draftRig == null) throw new IllegalStateException("Nothing to build");
        draftRig.apply();
        notify("built");
        return draftAsset;
    }

    public Asset getDraftAsset() { return draftAsset; }
    public Rig getDraftRig() { return draftRig; }
    public Joint getActiveJoint() { return activeJoint; }
}
