package svgstudio.project;

import java.util.ArrayList;
import java.util.List;

/**
 * Direct parametric geometry for basic shapes (NO tracing/smoothing/fitting).
 * Per plan: line/rectangle/polygon are direct; circle/ellipse are parametric.
 */
public final class GeometryFactory {
    private GeometryFactory() {}

    public static Curve line(String id, double x1, double y1, double x2, double y2) {
        Curve c = new Curve(id);
        Point p0 = new Point(x1, y1);
        Point p3 = new Point(x2, y2);
        Point c1 = new Point((2*x1+x2)/3.0, (2*y1+y2)/3.0);
        Point c2 = new Point((x1+2*x2)/3.0, (y1+2*y2)/3.0);
        c.addSegment(new CubicBezierSegment(p0, c1, c2, p3));
        return c;
    }

    public static Curve polyline(String id, List<Point> points, boolean closed) {
        Curve c = new Curve(id);
        if (points == null || points.size() < 2) return c;
        for (int i = 0; i < points.size() - 1; i++) {
            Point a = points.get(i), b = points.get(i+1);
            c.addSegment(new CubicBezierSegment(a,
                    new Point((2*a.x+b.x)/3.0,(2*a.y+b.y)/3.0),
                    new Point((a.x+2*b.x)/3.0,(a.y+2*b.y)/3.0), b));
        }
        if (closed && points.size() > 2) {
            Point a = points.get(points.size()-1), b = points.get(0);
            c.addSegment(new CubicBezierSegment(a,
                    new Point((2*a.x+b.x)/3.0,(2*a.y+b.y)/3.0),
                    new Point((a.x+2*b.x)/3.0,(a.y+2*b.y)/3.0), b));
            c.setClosed(true);
        }
        return c;
    }

    public static Curve rectangle(String id, double x, double y, double w, double h) {
        List<Point> pts = new ArrayList<>();
        pts.add(new Point(x, y));
        pts.add(new Point(x + w, y));
        pts.add(new Point(x + w, y + h));
        pts.add(new Point(x, y + h));
        return polyline(id, pts, true);
    }

    public static Curve polygon(String id, List<Point> points) {
        return polyline(id, points, true);
    }

    /** Circle/ellipse as 4 cubic Bezier arcs (analytic, no tracing). */
    public static Curve ellipse(String id, double cx, double cy, double rx, double ry) {
        // kappa for quarter circle
        double k = 0.5522847498307936;
        double ox = rx * k, oy = ry * k;
        Point p0 = new Point(cx - rx, cy);
        Point p1 = new Point(cx, cy - ry);
        Point p2 = new Point(cx + rx, cy);
        Point p3 = new Point(cx, cy + ry);
        Curve c = new Curve(id);
        c.addSegment(new CubicBezierSegment(p0, new Point(p0.x, p0.y - oy), new Point(p1.x - ox, p1.y), p1));
        c.addSegment(new CubicBezierSegment(p1, new Point(p1.x + ox, p1.y), new Point(p2.x, p2.y - oy), p2));
        c.addSegment(new CubicBezierSegment(p2, new Point(p2.x, p2.y + oy), new Point(p3.x + ox, p3.y), p3));
        c.addSegment(new CubicBezierSegment(p3, new Point(p3.x - ox, p3.y), new Point(p0.x, p0.y + oy), p0));
        c.setClosed(true);
        return c;
    }

    public static Curve circle(String id, double cx, double cy, double r) {
        return ellipse(id, cx, cy, r, r);
    }
}
