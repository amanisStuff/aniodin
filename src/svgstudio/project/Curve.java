package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Curve {
    private final String id;
    private final List<String> pointsOrSegments = new ArrayList<>();

    public Curve(String id) {
        this.id = id;
    }

    public String getId() { return id; }

    public List<String> getPointsOrSegments() {
        return Collections.unmodifiableList(pointsOrSegments);
    }

    public void addPoint(String point) { pointsOrSegments.add(point); }
}
