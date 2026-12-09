package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DollTemplateLibrary {
    private final String id;
    private final List<DollTemplate> templates = new ArrayList<>();
    public DollTemplateLibrary(String id) { this.id=id; }
    public String getId() { return id; }
    public List<DollTemplate> listTorsos() { return Collections.unmodifiableList(templates); }
    public void addTemplate(DollTemplate t) { templates.add(t); }
    public DollTemplate getTemplate(String id) {
        for (DollTemplate t : templates) if (t.getId().equals(id)) return t;
        return null;
    }
}
