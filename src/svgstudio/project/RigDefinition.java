package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RigDefinition {
    private final List<Joint> joints = new ArrayList<>();
    private final List<JointParentRelation> partHierarchy = new ArrayList<>(); // joint-to-joint relations
    private final List<JointBinding> bindings = new ArrayList<>();

    public List<Joint> getJoints() { return Collections.unmodifiableList(joints); }
    public List<JointParentRelation> getPartHierarchy() { return Collections.unmodifiableList(partHierarchy); }
    public List<JointBinding> getBindings() { return Collections.unmodifiableList(bindings); }

    public void addJoint(Joint joint) { if (!joints.contains(joint)) joints.add(joint); }
    public void removeJoint(Joint joint) { joints.remove(joint); }
    public void addRelation(JointParentRelation relation) {
        partHierarchy.add(relation);
        relation.apply();
    }
    public void addBinding(JointBinding binding) { bindings.add(binding); }
    public void removeBinding(JointBinding binding) { bindings.remove(binding); }

    public Joint findJoint(String id) {
        for (Joint j : joints) if (j.getId().equals(id)) return j;
        return null;
    }
}
