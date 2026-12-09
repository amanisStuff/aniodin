package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Real SVG-path curve model: cubic Bezier segments with control points.
 * Curve-first: segments define the path; control points are internal.
 */
public class Curve {
    private final String id;
    private final List<CubicBezierSegment> segments = new ArrayList<>();
    private boolean closed;

    public Curve(String id) { this.id = id; }

    public String getId() { return id; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    public List<CubicBezierSegment> getSegments() { return Collections.unmodifiableList(segments); }

    public void addSegment(CubicBezierSegment seg) { segments.add(seg); }
    public void clearSegments() { segments.clear(); }

    public Point getStart() { return segments.isEmpty() ? null : segments.get(0).getP0(); }
    public Point getEnd() { return segments.isEmpty() ? null : segments.get(segments.size() - 1).getP3(); }

    /** Append segments, ensuring continuity (adjusts first p0 to last p3 if needed). */
    public void appendSegments(List<CubicBezierSegment> more) {
        for (CubicBezierSegment s : more) {
            if (!segments.isEmpty()) {
                Point last = getEnd();
                if (last != null && s.getP0().distance(last) > 1e-6) {
                    // bridge: make continuous
                    s = new CubicBezierSegment(last, s.getC1(), s.getC2(), s.getP3());
                }
            }
            segments.add(s);
        }
    }

    /** SVG path "d" attribute for this curve only. */
    public String toSvgPathD() {
        if (segments.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        Point cur = segments.get(0).getP0();
        sb.append("M ").append(cur.toSvg());
        for (CubicBezierSegment s : segments) {
            // if discontinuous, move
            if (s.getP0().distance(cur) > 1e-6) {
                sb.append(" M ").append(s.getP0().toSvg());
            }
            sb.append(" ").append(s.toSvgCommand());
            cur = s.getP3();
        }
        if (closed) sb.append(" Z");
        return sb.toString();
    }

    /** Total approximate length (chord sampling). */
    public double approximateLength() {
        double len = 0;
        for (CubicBezierSegment s : segments) {
            Point prev = s.getP0();
            for (int i = 1; i <= 20; i++) {
                Point p = s.pointAt(i / 20.0);
                len += prev.distance(p);
                prev = p;
            }
        }
        return len;
    }

    public Curve copy(String newId) {
        Curve c = new Curve(newId);
        c.closed = this.closed;
        for (CubicBezierSegment s : segments) c.addSegment(s);
        return c;
    }
}
