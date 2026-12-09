package svgstudio.scene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scene {
    private final String id;
    private String name;
    private Storyboard storyboard;
    private final List<SceneLayer> layers = new ArrayList<>();

    public Scene(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public Storyboard getStoryboard() { return storyboard; }
    public void setStoryboard(Storyboard storyboard) { this.storyboard = storyboard; }
    public List<SceneLayer> getLayers() { return Collections.unmodifiableList(layers); }
    public void addLayer(SceneLayer layer) { layers.add(layer); }

    public String export() {
        // Planning-level export stub
        return "<svg><!-- scene " + name + " layers=" + layers.size() + " --></svg>";
    }
}
