package svgstudio.scene;

public class SectionNode {
    private final String id;
    private String label;
    private String type;
    private double positionOrTime;

    public SectionNode(String id, String label, String type, double positionOrTime) {
        this.id=id; this.label=label; this.type=type; this.positionOrTime=positionOrTime;
    }
    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getType() { return type; }
    public double getPositionOrTime() { return positionOrTime; }
}
