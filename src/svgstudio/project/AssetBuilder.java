package svgstudio.project;

public interface AssetBuilder {
    void pickTorso(DollTemplate template);
    Joint addJoint(Part part);
    void moveJoint(Joint joint, double x, double y);
    void bindTarget(RigTarget target, Joint joint);
    Asset build();
}
