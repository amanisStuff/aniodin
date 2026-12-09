package svgstudio.scene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StoryboardSection {
    private final String id;
    private String title;
    private int order;
    private String notes;
    private final List<String> comments = new ArrayList<>();
    private final List<SectionNode> nodes = new ArrayList<>();

    public StoryboardSection(String id, String title, int order) { this.id=id; this.title=title; this.order=order; }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getOrder() { return order; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<String> getComments() { return Collections.unmodifiableList(comments); }
    public void addComment(String comment) { comments.add(comment); }
    public List<SectionNode> getNodes() { return Collections.unmodifiableList(nodes); }
    public void addNode(SectionNode node) { nodes.add(node); }
}
