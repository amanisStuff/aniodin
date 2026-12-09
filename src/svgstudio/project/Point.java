package svgstudio.project;

public class Point {
    public final double x;
    public final double y;

    public Point(double x, double y) { this.x = x; this.y = y; }

    public double distance(Point other) {
        double dx = x - other.x; double dy = y - other.y;
        return Math.hypot(dx, dy);
    }

    public Point add(Point o) { return new Point(x + o.x, y + o.y); }
    public Point sub(Point o) { return new Point(x - o.x, y - o.y); }
    public Point mul(double s) { return new Point(x * s, y * s); }

    public String toSvg() {
        return fmt(x) + " " + fmt(y);
    }

    public static String fmt(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9) return Long.toString(Math.round(v));
        String s = String.format(java.util.Locale.US, "%.4f", v);
        // trim trailing zeros
        int end = s.length();
        while (end > 2 && s.charAt(end - 1) == '0') end--;
        if (s.charAt(end - 1) == '.') end--;
        return s.substring(0, end);
    }

    @Override
    public String toString() { return "(" + fmt(x) + "," + fmt(y) + ")"; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point)) return false;
        Point p = (Point) o;
        return Math.abs(x - p.x) < 1e-9 && Math.abs(y - p.y) < 1e-9;
    }
    @Override
    public int hashCode() { return Double.hashCode(Math.round(x*1e6)) * 31 + Double.hashCode(Math.round(y*1e6)); }
}
