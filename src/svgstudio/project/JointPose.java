package svgstudio.project;

public class JointPose {
    private double x;
    private double y;
    private double rotation;
    private double scaleX = 1.0;
    private double scaleY = 1.0;

    public JointPose() {}

    public JointPose(double x, double y, double rotation) {
        this.x = x; this.y = y; this.rotation = rotation;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getRotation() { return rotation; }
    public void setRotation(double rotation) { this.rotation = rotation; }
    public double getScaleX() { return scaleX; }
    public void setScaleX(double scaleX) { this.scaleX = scaleX; }
    public double getScaleY() { return scaleY; }
    public void setScaleY(double scaleY) { this.scaleY = scaleY; }

    public JointPose copy() {
        JointPose p = new JointPose(x, y, rotation);
        p.scaleX = scaleX; p.scaleY = scaleY; return p;
    }
}
