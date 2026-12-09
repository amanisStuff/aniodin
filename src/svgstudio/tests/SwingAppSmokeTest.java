package svgstudio.tests;

import svgstudio.editing.AddShapeCommand;
import svgstudio.editing.EditorSession;
import svgstudio.project.*;
import svgstudio.scene.*;
import java.nio.file.*;
import java.util.*;

public class SwingAppSmokeTest {
    public static void main(String[] args) throws Exception {
        // Headless smoke: simulate what the Swing canvas does (no UI shown)
        Project project = new Project("p1", "Smoke");
        EditorSession session = new EditorSession(project);
        Asset asset = new Asset("asset-1", "Asset 1", "object");
        Part part = new Part("part-1", "Layer 1");
        asset.addPart(part);
        project.getAssetLibrary().addAsset(asset);
        Scene scene = new Scene("scene-1", "Scene 1");
        scene.addLayer(new SceneLayer(new AssetRef(asset.getId(), project.getAssetLibrary().getId())));
        project.addScene(scene);

        // Freehand (traced)
        List<Point> sketch = new ArrayList<>();
        for (int i=0;i<=30;i++) sketch.add(new Point(10+i*5, 50 + Math.sin(i/4.0)*20));
        Curve traced = CurveTracer.traceToCurve("curve-1", sketch, 2.0, 30);
        Shape freehand = new Shape("shape-1"); freehand.addCurve(traced); freehand.setStyle(style());
        session.dispatch(new AddShapeCommand(part, freehand));

        // Direct parametric shapes (no tracing)
        Shape rect = new Shape("shape-2"); rect.addCurve(GeometryFactory.rectangle("r1", 200, 40, 120, 80)); rect.setStyle(style());
        session.dispatch(new AddShapeCommand(part, rect));
        Shape ellipse = new Shape("shape-3"); ellipse.addCurve(GeometryFactory.ellipse("e1", 420, 90, 50, 30)); ellipse.setStyle(style());
        session.dispatch(new AddShapeCommand(part, ellipse));

        if (part.getShapes().size() != 3) throw new RuntimeException("expected 3 shapes");
        session.undo();
        if (part.getShapes().size() != 2) throw new RuntimeException("undo failed");
        session.redo();
        if (part.getShapes().size() != 3) throw new RuntimeException("redo failed");

        String svg = scene.export(project.getAssetLibrary());
        Files.createDirectories(Paths.get("out"));
        Files.write(Paths.get("out/smoke.svg"), svg.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        boolean ok = svg.contains("<path") && svg.contains("id=\"shape-1\"") && svg.contains("id=\"shape-2\"") && svg.contains("id=\"shape-3\"");
        System.out.println("SHAPES=" + part.getShapes().size());
        System.out.println("TRACED_SEGMENTS=" + traced.getSegments().size());
        System.out.println("SVG_HAS_PATHS=" + svg.contains("<path"));
        System.out.println("SVG_OK=" + ok);
        if (!ok) throw new RuntimeException("svg missing expected content");
        System.out.println("SMOKE_OK");
    }
    private static Style style(){ Style s=new Style(); s.setStroke("#1f1f1f"); s.setFill("none"); s.setStrokeWidth(2.0); return s; }
}
