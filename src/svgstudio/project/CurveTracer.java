package svgstudio.project;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java port of animathor/src/bezier.py (curve-first freehand tracing).
 * Pipeline: clean (dedupe) -> smooth -> RDP simplify -> fit cubic Beziers (max_points).
 * Basic shapes must NOT use this (they are direct parametric geometry).
 */
public final class CurveTracer {

    private CurveTracer() {}

    public static final String ALGO_FIT = "fit";
    public static final String ALGO_CATMULL_ROM = "catmull-rom";
    public static final String ALGO_SINGLE = "single";

    public static double distance(Point a, Point b) { return a.distance(b); }

    public static List<Point> rdp(List<Point> points, double epsilon) {
        if (points.size() < 3) return new ArrayList<>(points);
        Point start = points.get(0);
        Point end = points.get(points.size() - 1);
        int index = -1;
        double dmax = 0.0;
        double sx = start.x, sy = start.y, ex = end.x, ey = end.y;
        double dx = ex - sx, dy = ey - sy;
        double segLenSq = dx * dx + dy * dy;
        for (int i = 1; i < points.size() - 1; i++) {
            Point p = points.get(i);
            double d;
            if (segLenSq == 0) {
                d = p.distance(start);
            } else {
                double t = ((p.x - sx) * dx + (p.y - sy) * dy) / segLenSq;
                t = Math.max(0.0, Math.min(1.0, t));
                Point proj = new Point(sx + t * dx, sy + t * dy);
                d = p.distance(proj);
            }
            if (d > dmax) { index = i; dmax = d; }
        }
        if (dmax > epsilon) {
            List<Point> left = rdp(points.subList(0, index + 1), epsilon);
            List<Point> right = rdp(points.subList(index, points.size()), epsilon);
            List<Point> out = new ArrayList<>(left.subList(0, left.size() - 1));
            out.addAll(right);
            return out;
        }
        List<Point> out = new ArrayList<>();
        out.add(start); out.add(end);
        return out;
    }

    public static List<Point> smoothPoints(List<Point> points, int iterations) {
        List<Point> pts = new ArrayList<>(points);
        if (pts.size() < 3 || iterations <= 0) return pts;
        for (int it = 0; it < iterations; it++) {
            if (pts.size() < 3) break;
            List<Point> next = new ArrayList<>();
            next.add(pts.get(0));
            for (int i = 1; i < pts.size() - 1; i++) {
                Point a = pts.get(i - 1), b = pts.get(i), c = pts.get(i + 1);
                next.add(new Point((a.x + b.x * 2 + c.x) / 4.0, (a.y + b.y * 2 + c.y) / 4.0));
            }
            next.add(pts.get(pts.size() - 1));
            pts = next;
        }
        return pts;
    }

    private static List<Point> dedupe(List<Point> points, double minDist) {
        if (points.isEmpty()) return new ArrayList<>();
        List<Point> filtered = new ArrayList<>();
        filtered.add(points.get(0));
        for (int i = 1; i < points.size(); i++) {
            Point p = points.get(i);
            if (p.distance(filtered.get(filtered.size() - 1)) >= minDist) filtered.add(p);
        }
        return filtered;
    }

    private static List<Point> subsample(List<Point> points, int maxPoints) {
        if (points.size() <= maxPoints) return new ArrayList<>(points);
        if (maxPoints <= 2) {
            List<Point> out = new ArrayList<>(); out.add(points.get(0)); out.add(points.get(points.size()-1)); return out;
        }
        int last = points.size() - 1;
        List<Point> result = new ArrayList<>();
        int seen = -1;
        for (int i = 0; i < maxPoints; i++) {
            int idx = (int) Math.round((double) i * last / (maxPoints - 1));
            idx = Math.max(seen + 1, Math.min(idx, last));
            if (idx > seen) { result.add(points.get(idx)); seen = idx; }
        }
        if (!result.get(result.size() - 1).equals(points.get(last))) {
            if (result.size() < maxPoints) result.add(points.get(last));
            else result.set(result.size() - 1, points.get(last));
        }
        return result;
    }

    private static double[] normalizeT(List<Point> points) {
        int n = points.size();
        double[] t = new double[n];
        if (n == 1) { t[0] = 0.0; return t; }
        double total = 0.0;
        for (int i = 1; i < n; i++) { total += points.get(i - 1).distance(points.get(i)); t[i] = total; }
        if (total == 0) { for (int i = 0; i < n; i++) t[i] = (double) i / (n - 1); return t; }
        for (int i = 0; i < n; i++) t[i] /= total;
        return t;
    }

    public static CubicBezierSegment fitSingleCubicBezier(List<Point> points) {
        if (points.size() < 2) return null;
        if (points.size() == 2) {
            Point p0 = points.get(0), p3 = points.get(1);
            Point c1 = new Point((2*p0.x + p3.x)/3.0, (2*p0.y + p3.y)/3.0);
            Point c2 = new Point((p0.x + 2*p3.x)/3.0, (p0.y + 2*p3.y)/3.0);
            return new CubicBezierSegment(p0, c1, c2, p3);
        }
        Point p0 = points.get(0);
        Point p3 = points.get(points.size() - 1);
        double[] ts = normalizeT(points);
        double s11=0,s12=0,s22=0,bx=0,by=0,cx=0,cy=0;
        for (int i = 0; i < points.size(); i++) {
            Point p = points.get(i);
            double t = ts[i];
            double b1 = 3.0 * (1-t) * (1-t) * t;
            double b2 = 3.0 * (1-t) * t * t;
            double b0 = (1-t)*(1-t)*(1-t);
            double b3 = t*t*t;
            s11 += b1*b1; s12 += b1*b2; s22 += b2*b2;
            double rx = p.x - b0*p0.x - b3*p3.x;
            double ry = p.y - b0*p0.y - b3*p3.y;
            bx += b1*rx; by += b1*ry; cx += b2*rx; cy += b2*ry;
        }
        double det = s11*s22 - s12*s12;
        Point c1, c2;
        if (Math.abs(det) < 1e-8) {
            c1 = new Point((2*p0.x + p3.x)/3.0, (2*p0.y + p3.y)/3.0);
            c2 = new Point((p0.x + 2*p3.x)/3.0, (p0.y + 2*p3.y)/3.0);
        } else {
            double inv11 = s22/det, inv22 = s11/det, inv12 = -s12/det;
            c1 = new Point(inv11*bx + inv12*cx, inv11*by + inv12*cy);
            c2 = new Point(inv12*bx + inv22*cx, inv12*by + inv22*cy);
        }
        return new CubicBezierSegment(p0, c1, c2, p3);
    }

    private static List<Integer> indicesForSimplified(List<Point> smoothed, List<Point> simplified) {
        List<Integer> indices = new ArrayList<>();
        int j = 0;
        for (int i = 0; i < smoothed.size() && j < simplified.size(); i++) {
            Point p = smoothed.get(i), q = simplified.get(j);
            if (Math.abs(p.x - q.x) <= 1e-9 && Math.abs(p.y - q.y) <= 1e-9) { indices.add(i); j++; }
        }
        if (indices.size() != simplified.size()) {
            indices = new ArrayList<>();
            int start = 0;
            for (Point q : simplified) {
                int bestI = start; double bestD = Double.POSITIVE_INFINITY;
                for (int i = start; i < smoothed.size(); i++) {
                    double d = (smoothed.get(i).x-q.x)*(smoothed.get(i).x-q.x) + (smoothed.get(i).y-q.y)*(smoothed.get(i).y-q.y);
                    if (d < bestD) { bestD = d; bestI = i; }
                }
                indices.add(bestI);
                start = Math.min(bestI + 1, smoothed.size() - 1);
            }
        }
        return indices;
    }

    public static List<CubicBezierSegment> enforceSmoothInternalJoins(List<CubicBezierSegment> beziers) {
        if (beziers.size() < 2) return new ArrayList<>(beziers);
        List<CubicBezierSegment> segs = new ArrayList<>(beziers);
        for (int k = 0; k < segs.size() - 1; k++) {
            CubicBezierSegment a = segs.get(k);
            CubicBezierSegment b = segs.get(k + 1);
            Point node = a.getP3();
            Point c2 = a.getC2();
            Point c1 = b.getC1();
            double vx = ((node.x - c2.x) + (c1.x - node.x)) / 2.0;
            double vy = ((node.y - c2.y) + (c1.y - node.y)) / 2.0;
            segs.set(k, new CubicBezierSegment(a.getP0(), a.getC1(), new Point(node.x - vx, node.y - vy), node));
            segs.set(k + 1, new CubicBezierSegment(node, new Point(node.x + vx, node.y + vy), b.getC2(), b.getP3()));
        }
        return segs;
    }

    public static List<CubicBezierSegment> fitPolylineToBeziers(List<Point> smoothed, List<Point> simplified) {
        List<CubicBezierSegment> beziers = new ArrayList<>();
        if (simplified.size() < 2) return beziers;
        if (simplified.size() == 2) {
            CubicBezierSegment s = fitSingleCubicBezier(smoothed.isEmpty() ? simplified : smoothed);
            if (s != null) beziers.add(s);
            return beziers;
        }
        List<Integer> indices = indicesForSimplified(smoothed, simplified);
        for (int k = 0; k < indices.size() - 1; k++) {
            int i0 = indices.get(k), i1 = indices.get(k + 1);
            if (i1 < i0) { int t=i0; i0=i1; i1=t; }
            List<Point> segPts = new ArrayList<>(smoothed.subList(i0, Math.min(i1 + 1, smoothed.size())));
            if (segPts.size() < 2) { segPts = new ArrayList<>(); segPts.add(simplified.get(k)); segPts.add(simplified.get(k+1)); }
            // ensure endpoints match nodes exactly
            segPts.set(0, simplified.get(k));
            segPts.set(segPts.size()-1, simplified.get(k+1));
            CubicBezierSegment fitted = fitSingleCubicBezier(segPts);
            if (fitted != null) beziers.add(fitted);
            else {
                Point p0=simplified.get(k), p3=simplified.get(k+1);
                beziers.add(new CubicBezierSegment(p0, new Point((2*p0.x+p3.x)/3.0,(2*p0.y+p3.y)/3.0),
                        new Point((p0.x+2*p3.x)/3.0,(p0.y+2*p3.y)/3.0), p3));
            }
        }
        return enforceSmoothInternalJoins(beziers);
    }

    public static List<CubicBezierSegment> catmullRomToBeziers(List<Point> points, double tension) {
        List<Point> pts = new ArrayList<>(points);
        List<CubicBezierSegment> beziers = new ArrayList<>();
        if (pts.size() < 2) return beziers;
        if (pts.size() == 2) {
            Point p0=pts.get(0), p1=pts.get(1);
            beziers.add(new CubicBezierSegment(p0, new Point((2*p0.x+p1.x)/3.0,(2*p0.y+p1.y)/3.0),
                    new Point((p0.x+2*p1.x)/3.0,(p0.y+2*p1.y)/3.0), p1));
            return beziers;
        }
        List<Point> ext = new ArrayList<>(); ext.add(pts.get(0)); ext.addAll(pts); ext.add(pts.get(pts.size()-1));
        double s = (1.0 - tension) / 6.0;
        for (int i = 0; i < pts.size() - 1; i++) {
            Point p0=ext.get(i), p1=ext.get(i+1), p2=ext.get(i+2), p3=ext.get(i+3);
            Point c1 = new Point(p1.x + (p2.x-p0.x)*s, p1.y + (p2.y-p0.y)*s);
            Point c2 = new Point(p2.x - (p3.x-p1.x)*s, p2.y - (p3.y-p1.y)*s);
            beziers.add(new CubicBezierSegment(p1, c1, c2, p2));
        }
        return beziers;
    }

    /** Full pipeline (matches animathor brushpath_to_beziers). */
    public static List<CubicBezierSegment> trace(List<Point> rawPoints, double simplifyEpsilon,
                                                 double tension, Integer maxPoints, String algorithm) {
        if (rawPoints == null || rawPoints.size() < 2) return new ArrayList<>();
        // 1) clean: remove near-duplicates
        List<Point> filtered = dedupe(rawPoints, 0.5);
        if (filtered.size() < 2) return new ArrayList<>();
        // 2) smooth
        List<Point> smoothed = smoothPoints(filtered, 2);
        // 3) choose algorithm
        String algo = (algorithm == null) ? ALGO_FIT : algorithm;
        if (ALGO_SINGLE.equals(algo)) {
            List<CubicBezierSegment> out = new ArrayList<>();
            CubicBezierSegment s = fitSingleCubicBezier(smoothed);
            if (s != null) out.add(s); return out;
        }
        // 4) simplify (RDP)
        List<Point> simplified = rdp(smoothed, simplifyEpsilon);
        // 5) enforce max_points
        if (maxPoints != null && maxPoints >= 2 && simplified.size() > maxPoints) {
            double eps = simplifyEpsilon;
            for (int i = 0; i < 12 && simplified.size() > maxPoints; i++) {
                eps *= 1.6;
                simplified = rdp(smoothed, eps);
            }
            if (simplified.size() > maxPoints) simplified = subsample(simplified, maxPoints);
        }
        if (simplified.size() < 2) return new ArrayList<>();
        if (simplified.size() == 2) {
            List<CubicBezierSegment> out = new ArrayList<>();
            CubicBezierSegment s = fitSingleCubicBezier(smoothed);
            if (s != null) out.add(s); return out;
        }
        if (ALGO_CATMULL_ROM.equals(algo)) return catmullRomToBeziers(simplified, tension);
        // default fit
        return fitPolylineToBeziers(smoothed, simplified);
    }

    /** Convenience: build a Curve from raw sketch points (freehand tool). */
    public static Curve traceToCurve(String id, List<Point> rawPoints, double simplifyEpsilon, Integer maxPoints) {
        Curve c = new Curve(id);
        c.appendSegments(trace(rawPoints, simplifyEpsilon, 0.0, maxPoints, ALGO_FIT));
        // closed if endpoints near
        if (rawPoints.size() > 2 && rawPoints.get(0).distance(rawPoints.get(rawPoints.size()-1)) < 6.0) {
            c.setClosed(true);
        }
        return c;
    }
}
