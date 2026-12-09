package svgstudio.tests;

import svgstudio.project.*;
import svgstudio.scene.*;
import java.util.*;

public class CurveTracerTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testDedupeAndSmoothPreserveEndpoints();
        testRdpSimplifiesCollinear();
        testFitSingleCubicEndpoints();
        testTraceProducesSegments();
        testTraceRespectsMaxPoints();
        testTraceSingleAndCatmull();
        testTraceClosedDetection();
        testGeometryFactoryDirectParametric();
        testSvgPathExport();
        testSceneExport();

        System.out.println("PASSED=" + passed);
        System.out.println("FAILED=" + failed);
        if (failed > 0) System.exit(1);
        System.out.println("ALL TESTS OK");
    }

    private static void assertTrue(String name, boolean cond) {
        if (cond) { passed++; System.out.println("PASS: " + name); }
        else { failed++; System.out.println("FAIL: " + name); }
    }
    private static void assertNear(String name, double a, double b, double eps) {
        assertTrue(name + " (" + a + " ~= " + b + ")", Math.abs(a - b) <= eps);
    }

    private static void testDedupeAndSmoothPreserveEndpoints() {
        List<Point> pts = Arrays.asList(new Point(0,0), new Point(0.1,0.1), new Point(1,0), new Point(2,0), new Point(2,0));
        List<Point> smoothed = CurveTracer.smoothPoints(pts, 2);
        assertTrue("smooth preserves first endpoint", smoothed.get(0).distance(new Point(0,0)) < 1e-9);
        assertTrue("smooth preserves last endpoint", smoothed.get(smoothed.size()-1).distance(new Point(2,0)) < 1e-9);
        List<CubicBezierSegment> segs = CurveTracer.trace(pts, 1.0, 0.0, null, CurveTracer.ALGO_FIT);
        assertTrue("trace handles near-duplicates", segs.size() >= 1);
    }

    private static void testRdpSimplifiesCollinear() {
        List<Point> line = new ArrayList<>();
        for (int i=0;i<=10;i++) line.add(new Point(i*10, 0));
        List<Point> simplified = CurveTracer.rdp(line, 1.0);
        assertTrue("RDP collinear reduces to 2 points", simplified.size() == 2);
        assertNear("RDP start x", simplified.get(0).x, 0, 1e-9);
        assertNear("RDP end x", simplified.get(1).x, 100, 1e-9);
    }

    private static void testFitSingleCubicEndpoints() {
        List<Point> pts = new ArrayList<>();
        for (int i=0;i<=20;i++) {
            double t = i/20.0;
            pts.add(new Point(t*100, Math.sin(t*Math.PI)*20));
        }
        CubicBezierSegment seg = CurveTracer.fitSingleCubicBezier(pts);
        assertTrue("fitSingle returns segment", seg != null);
        assertNear("fitSingle p0.x", seg.getP0().x, 0, 1e-6);
        assertNear("fitSingle p0.y", seg.getP0().y, 0, 1e-6);
        assertNear("fitSingle p3.x", seg.getP3().x, 100, 1e-6);
        assertNear("fitSingle p3.y", seg.getP3().y, 0, 1e-3);
        Point mid = seg.pointAt(0.5);
        assertTrue("fitSingle midpoint y near arc top", mid.y > 10 && mid.y < 30);
    }

    private static void testTraceProducesSegments() {
        List<Point> sketch = new ArrayList<>();
        for (int i=0;i<=30;i++) {
            double t = i/30.0;
            sketch.add(new Point(10 + t*100, 50 + 30*Math.sin(t*Math.PI*2) + (i%2==0?0.2:-0.2)));
        }
        List<CubicBezierSegment> segs = CurveTracer.trace(sketch, 2.0, 0.0, null, CurveTracer.ALGO_FIT);
        assertTrue("trace produces segments", segs.size() >= 1);
        assertNear("trace starts at sketch start", segs.get(0).getP0().x, sketch.get(0).x, 0.5);
        assertNear("trace ends at sketch end", segs.get(segs.size()-1).getP3().x, sketch.get(sketch.size()-1).x, 0.5);
        for (int i=1;i<segs.size();i++) {
            assertTrue("segments continuous at join "+i, segs.get(i-1).getP3().distance(segs.get(i).getP0()) < 1e-6);
        }
    }

    private static void testTraceRespectsMaxPoints() {
        List<Point> sketch = new ArrayList<>();
        for (int i=0;i<=100;i++) {
            double t=i/100.0;
            sketch.add(new Point(t*200, 50*Math.sin(t*4*Math.PI)));
        }
        List<CubicBezierSegment> segs = CurveTracer.trace(sketch, 0.5, 0.0, 4, CurveTracer.ALGO_FIT);
        assertTrue("max_points limits segment count (<=3)", segs.size() <= 3);
        assertTrue("max_points still produces >=1", segs.size() >= 1);
        assertNear("max_points preserves end x", segs.get(segs.size()-1).getP3().x, 200, 1.0);
    }

    private static void testTraceSingleAndCatmull() {
        List<Point> sketch = new ArrayList<>();
        for (int i=0;i<=20;i++) sketch.add(new Point(i*5, (i%2==0?0:10)));
        List<CubicBezierSegment> single = CurveTracer.trace(sketch, 2.0, 0.0, null, CurveTracer.ALGO_SINGLE);
        assertTrue("single algo returns 1 segment", single.size() == 1);
        List<CubicBezierSegment> cr = CurveTracer.trace(sketch, 2.0, 0.0, null, CurveTracer.ALGO_CATMULL_ROM);
        assertTrue("catmull-rom returns segments", cr.size() >= 1);
    }

    private static void testTraceClosedDetection() {
        List<Point> circleish = new ArrayList<>();
        for (int i=0;i<=40;i++) {
            double a = 2*Math.PI*i/40.0;
            circleish.add(new Point(50 + 20*Math.cos(a), 50 + 20*Math.sin(a)));
        }
        circleish.set(circleish.size()-1, new Point(circleish.get(0).x + 1, circleish.get(0).y + 1));
        Curve c = CurveTracer.traceToCurve("c", circleish, 2.0, 20);
        assertTrue("closed sketch detected as closed", c.isClosed());
        assertTrue("traced curve has segments", c.getSegments().size() > 1);
    }

    private static void testGeometryFactoryDirectParametric() {
        Curve line = GeometryFactory.line("l", 0,0, 10,0);
        assertTrue("line has 1 segment", line.getSegments().size() == 1);
        assertNear("line end x", line.getEnd().x, 10, 1e-9);
        String d = line.toSvgPathD();
        assertTrue("line SVG has M and C", d.contains("M ") && d.contains(" C "));

        Curve rect = GeometryFactory.rectangle("r", 0,0, 10,5);
        assertTrue("rect has 4 segments", rect.getSegments().size() == 4);
        assertTrue("rect is closed", rect.isClosed());
        assertTrue("rect SVG has Z", rect.toSvgPathD().contains(" Z"));

        Curve circle = GeometryFactory.circle("c", 50,50, 10);
        assertTrue("circle has 4 segments", circle.getSegments().size() == 4);
        assertTrue("circle closed", circle.isClosed());
        Point left = circle.getSegments().get(0).getP0();
        assertNear("circle starts at leftmost", left.x, 40, 1e-6);
        assertNear("circle leftmost y", left.y, 50, 1e-6);
        Point top = circle.getSegments().get(0).getP3();
        assertNear("circle top x", top.x, 50, 1e-6);
        assertNear("circle top y", top.y, 40, 1e-6);

        Curve ellipse = GeometryFactory.ellipse("e", 0,0, 20, 10);
        Point eTop = ellipse.getSegments().get(0).getP3();
        assertNear("ellipse top y", eTop.y, -10, 1e-6);

        List<Point> tri = Arrays.asList(new Point(0,0), new Point(10,0), new Point(5,8));
        Curve poly = GeometryFactory.polygon("p", tri);
        assertTrue("polygon has 3 segments", poly.getSegments().size() == 3);
        assertTrue("polygon closed", poly.isClosed());
    }

    private static void testSvgPathExport() {
        Shape s = new Shape("s1");
        s.addCurve(GeometryFactory.rectangle("r", 1,2,3,4));
        Style st = new Style(); st.setStroke("#f00"); st.setFill("#0f0"); st.setStrokeWidth(2);
        s.setStyle(st);
        String el = s.toSvgPathElement();
        assertTrue("path element has path tag", el.startsWith("<path"));
        assertTrue("path element has d attr", el.contains("d=\"M 1 2"));
        assertTrue("path element has stroke", el.contains("stroke=\"#f00\""));
        assertTrue("path element has fill", el.contains("fill=\"#0f0\""));
    }

    private static void testSceneExport() {
        Project project = new Project("p","P");
        Asset a = new Asset("a1","A","object");
        Part p = new Part("p1","P1");
        Shape eye = new Shape("eye"); eye.addCurve(GeometryFactory.circle("ec",10,10,5)); eye.setStyle(new Style());
        Shape pupil = new Shape("pupil"); pupil.addCurve(GeometryFactory.circle("pc",11,10,2)); pupil.setStyle(new Style());
        ShapeComposition comp = new ShapeComposition();
        comp.addShape(eye); comp.addShape(pupil);
        comp.addRelation(new ClipRelation(pupil, eye));
        comp.addRelation(new LayerRelation(pupil, 2));
        comp.addRelation(new BooleanRelation(eye, BooleanOp.UNION, pupil));
        p.setComposition(comp); p.addShape(eye); p.addShape(pupil); a.addPart(p);
        project.getAssetLibrary().addAsset(a);
        Scene scene = new Scene("s1","S");
        scene.addLayer(new SceneLayer(new AssetRef("a1", project.getAssetLibrary().getId())));
        String svg = scene.export(project.getAssetLibrary());
        assertTrue("scene svg has xml header", svg.contains("<?xml"));
        assertTrue("scene svg has svg root", svg.contains("<svg"));
        assertTrue("scene svg has path", svg.contains("<path"));
        assertTrue("scene svg has clipPath def", svg.contains("<clipPath"));
        assertTrue("scene svg has clip-path use", svg.contains("clip-path=\"url(#"));
        assertTrue("scene svg has boolean comment", svg.contains("<!-- boolean UNION"));
        assertTrue("scene svg has layer group", svg.contains("id=\"layers\""));
        assertTrue("scene svg closes", svg.trim().endsWith("</svg>"));
    }
}
