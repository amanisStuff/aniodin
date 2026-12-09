package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Project {
    private final String id;
    private String name;
    private final AssetLibrary assetLibrary;
    private final ShapeLibrary shapeLibrary;
    private final DollTemplateLibrary dollTemplateLibrary;
    private final List<svgstudio.scene.Scene> scenes = new ArrayList<>();

    public Project(String id, String name) {
        this.id = id; this.name = name;
        this.assetLibrary = new AssetLibrary(id + "-assets");
        this.shapeLibrary = new ShapeLibrary(id + "-shapes");
        this.dollTemplateLibrary = new DollTemplateLibrary(id + "-dolls");
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public AssetLibrary getAssetLibrary() { return assetLibrary; }
    public ShapeLibrary getShapeLibrary() { return shapeLibrary; }
    public DollTemplateLibrary getDollTemplateLibrary() { return dollTemplateLibrary; }
    public List<svgstudio.scene.Scene> getScenes() { return Collections.unmodifiableList(scenes); }

    public void addScene(svgstudio.scene.Scene scene) { scenes.add(scene); }
    public void open() { /* load project state */ }
    public void save() { /* persist project state */ }
}
