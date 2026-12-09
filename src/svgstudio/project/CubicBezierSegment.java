package svgstudio.project;

public class CubicBezierSegment {
    private final Point p0;
    private final Point c1;
    private final Point c2;
    private final Point p3;

    public CubicBezierSegment(Point p0, Point c1, Point c2, Point p3) {
        this.p0 = p0; this.c1 = c1; this.c2 = c2; this.p3 = p3;
    }

    public Point getP0() { return p0; }
    public Point getC1() { return c1; }
    public Point getC2() { return c2; }
    public Point getP3() { return p3; }

    public Point pointAt(double t) {
        double mt = 1.0 - t;
        double mt2 = mt * mt;
        double t2 = t * t;
        double a = mt2 * mt;
        double b = 3.0 * mt2 * t;
        double c = 3.0 * mt * t2;
        double d = t * t2;
        return new Point(
            a * p0.x + b * c1.x + c * c2.x + d * p3.x,
            a * p0.y + b * c1.y + c * c2.y + d * p3.y);
    }

    public Point derivativeAt(double t) {
        double mt = 1.0 - t;
        double a = 3.0 * mt * mt;
        double b = 6.0 * mt * t;
        double c = 3.0 * t * t;
        return new Point(
            a * (c1.x - p0.x) + b * (c2.x - c1.x) + c * (p3.x - c2.x),
            a * (c1.y - p0.y) + b * (c2.y - c1.y) + c * (p3.y - c2.y));
    }

    /** SVG path command fragment (assumes current point is p0). */
    public String toSvgCommand() {
        return "C " + c1.toSvg() + ", " + c2.toSvg() + ", " + p3.toSvg();
    }

    public CubicBezierSegment translated(double dx, double dy) {
        Point d = new Point(dx, dy);
        return new CubicBezierSegment(p0.add(d), c1.add(d), c2.add(d), p3.add(d));
    }
}
