package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Shape implements RigTarget {
    private final String id;
    private boolean closed;
    private final List<Curve> curves = new ArrayList<>();
    private Style style;
    private String transform;

    public Shape(String id) { this.id = id; }

    public String getId() { return id; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    public List<Curve> getCurves() { return Collections.unmodifiableList(curves); }
    public void addCurve(Curve curve) { curves.add(curve); }

    public Style getStyle() { return style; }
    public void setStyle(Style style) { this.style = style; }
    public String getTransform() { return transform; }
    public void setTransform(String transform) { this.transform = transform; }

    /** Combined SVG path d from all curves (curve-first geometry). */
    public String toPathD() {
        StringBuilder sb = new StringBuilder();
        for (Curve c : curves) {
            String d = c.toSvgPathD();
            if (d == null || d.isEmpty()) continue;
            if (sb.length() > 0) sb.append(" ");
            sb.append(d);
        }
        return sb.toString();
    }

    public String toSvgPathElement() {
        String d = toPathD();
        StringBuilder sb = new StringBuilder();
        sb.append("<path id=\"").append(escape(id)).append("\" d=\"").append(escape(d)).append("\"");
        sb.append(" fill=\"").append(style != null && style.getFill() != null ? escape(style.getFill()) : "none").append("\"");
        sb.append(" stroke=\"").append(style != null && style.getStroke() != null ? escape(style.getStroke()) : "black").append("\"");
        sb.append(" stroke-width=\"").append(style != null ? Point.fmt(style.getStrokeWidth()) : "1").append("\"");
        if (style != null && style.getOpacity() < 1.0) sb.append(" opacity=\"").append(Point.fmt(style.getOpacity())).append("\"");
        if (transform != null && !transform.isEmpty()) sb.append(" transform=\"").append(escape(transform)).append("\"");
        sb.append("/>");
        return sb.toString();
    }

    static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public Object worldTransform() {
        return "shape-transform:" + id;
    }
}
