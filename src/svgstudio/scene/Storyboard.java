package svgstudio.scene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Storyboard {
    private final String id;
    private final List<StoryboardSection> sections = new ArrayList<>();
    public Storyboard(String id) { this.id=id; }
    public String getId() { return id; }
    public List<StoryboardSection> getSections() { return Collections.unmodifiableList(sections); }
    public void addSection(StoryboardSection section) { sections.add(section); }
}
