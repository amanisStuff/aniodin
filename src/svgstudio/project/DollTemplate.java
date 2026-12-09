package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DollTemplate {
    private final String id;
    private final String name;
    private final String torso;
    private final List<JointType> jointPresets = new ArrayList<>();

    public DollTemplate(String id, String name, String torso) { this.id=id; this.name=name; this.torso=torso; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getTorso() { return torso; }
    public List<JointType> getJointPresets() { return Collections.unmodifiableList(jointPresets); }
    public void addJointPreset(JointType type) { jointPresets.add(type); }

    public Asset instantiate() {
        Asset asset = new Asset(id + "-asset", name, "character");
        Part torsoPart = new Part("torso", torso);
        asset.addPart(torsoPart);
        return asset;
    }
}
