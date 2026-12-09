package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositionResult {
    private final List<String> paths = new ArrayList<>();

    public List<String> getPaths() { return Collections.unmodifiableList(paths); }
    public void addPath(String path) { paths.add(path); }

    public void render() {
        // placeholder: real renderer would emit SVG paths
    }
}
