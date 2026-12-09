package svgstudio.project;

public class JointParentRelation {
    private final String id;
    private final Joint parent;
    private final Joint child;

    public JointParentRelation(String id, Joint parent, Joint child) {
        this.id = id; this.parent = parent; this.child = child;
    }
    public String getId() { return id; }
    public Joint getParent() { return parent; }
    public Joint getChild() { return child; }

    public void apply() {
        parent.addChild(child);
    }
}
