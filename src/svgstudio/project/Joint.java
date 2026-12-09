package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Joint {
    private final String id;
    private double x;
    private double y;
    private JointType type;
    private JointMotion motion;
    private final List<Joint> children = new ArrayList<>();

    public Joint(String id, JointType type) {
        this.id = id;
        setType(type);
    }

    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public JointType getType() { return type; }
    public JointMotion getMotion() { return motion; }
    public List<Joint> getChildren() { return Collections.unmodifiableList(children); }

    public void setType(JointType type) {
        this.type = type;
        this.motion = JointMotionFactory.create(type);
    }

    public void move(double x, double y) { this.x = x; this.y = y; }

    public JointPose applyMotion(JointPose pose) {
        return motion.clamp(pose);
    }

    public Object worldTransform() {
        return "joint-transform:" + id + "@" + x + "," + y;
    }

    public void addChild(Joint child) { if (!children.contains(child)) children.add(child); }
}
