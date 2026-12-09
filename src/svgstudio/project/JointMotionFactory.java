package svgstudio.project;

public class JointMotionFactory {
    public static JointMotion create(JointType type) {
        switch (type) {
            case HINGE: return new HingeMotion();
            case PIVOT: return new PivotMotion();
            case BALL_SOCKET: return new BallSocketMotion();
            case SADDLE: return new SaddleMotion();
            case CONDYLOID: return new CondyloidMotion();
            case GLIDING: return new GlidingMotion();
            default: throw new IllegalArgumentException("Unknown joint type: " + type);
        }
    }
}
