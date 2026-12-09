package svgstudio.project;

public class DeformationPreview implements RigChangeListener {
    private String lastEvent;
    @Override
    public void onRigChanged(String event) {
        this.lastEvent = event;
        render();
    }
    public void render() { /* planning-level preview render */ }
    public String getLastEvent() { return lastEvent; }
}
