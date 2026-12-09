package svgstudio.demo;

import svgstudio.editing.EditorSession;
import svgstudio.project.*;
import svgstudio.animation.*;
import svgstudio.scene.*;
import java.nio.file.*;
import java.util.*;

public class DemoMain {
    public static void main(String[] args) throws Exception {
        System.out.println("== SVG Animation Software demo (UML-aligned, real SVG) ==");
        Project project = new Project("p1", "Demo Project");
        EditorSession session = new EditorSession(project);
        seedShapeLibrary(project);
        Asset character = buildCharacter(project, session);
        addFaceComposition(character);
        addAnimation(character);
        Scene scene = buildScene(project, character);
        runUndoRedoDemo(session, character);

        String svg = scene.export(project.getAssetLibrary());
        Path out = Paths.get("out", "scene.svg");
        Files.createDirectories(out.getParent());
        Files.write(out, svg.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        System.out.println("SVG written: " + out.toAbsolutePath());
        System.out.println("SVG has <path>: " + svg.contains("<path"));
        System.out.println("SVG has clipPath: " + svg.contains("clipPath"));
        System.out.println("SVG has scene/layers: " + (svg.contains("id=\"scene-") && svg.contains("id=\"layers\"")));
        System.out.println("Animation snapshots: " + character.getAnimation().getSnapshots().size());
        System.out.println("OK");
    }

    private static void seedShapeLibrary(Project project) {
        Shape rect = new Shape("rect-template");
        rect.addCurve(GeometryFactory.rectangle("rect-outline", 0, 0, 40, 20)); // direct parametric, no tracing
        rect.setStyle(style("#444", "none", 1.5));
        project.getShapeLibrary().addBasicShape(rect);
        System.out.println("Shape library basic shape: " + project.getShapeLibrary().insert("rect-template").getId());
    }

    private static Asset buildCharacter(Project project, EditorSession session) {
        DollTemplate torso = new DollTemplate("torso-base", "Humanoid Torso", "torso");
        torso.addJointPreset(JointType.BALL_SOCKET);
        torso.addJointPreset(JointType.HINGE);
        project.getDollTemplateLibrary().addTemplate(torso);

        DollRigBuilder builder = new DollRigBuilder(session);
        builder.addListener(new DeformationPreview());
        builder.pickTorso(project.getDollTemplateLibrary().getTemplate("torso-base"));
        Part arm = new Part("arm", "Arm");
        Joint shoulder = builder.addJoint(arm);
        builder.setJointType(shoulder, JointType.BALL_SOCKET);
        builder.moveJoint(shoulder, 10, 20);
        Joint elbow = builder.addJoint(arm);
        builder.setJointType(elbow, JointType.HINGE);
        builder.moveJoint(elbow, 10, 60);

        // Freehand arm curve traced from sketch points (curve-first tracing pipeline)
        List<Point> sketch = new ArrayList<>();
        for (int i = 0; i <= 20; i++) {
            double t = i / 20.0;
            sketch.add(new Point(60 + 10 * Math.sin(t * Math.PI), 80 + t * 90 + 2 * Math.cos(t * 6)));
        }
        Curve tracedArm = CurveTracer.traceToCurve("arm-curve", sketch, 2.0, 12);
        Shape armShape = new Shape("arm-shape");
        armShape.addCurve(tracedArm);
        armShape.setStyle(style("#1f6feb", "none", 3.0));
        arm.addShape(armShape);
        builder.bindTarget(armShape, shoulder); // rig moves shape; shape relations compose only
        builder.previewPose();
        Asset character = builder.build();
        project.getAssetLibrary().addAsset(character);
        System.out.println("Built asset: " + character.getName() + " parts=" + character.getParts().size());
        System.out.println("Traced arm segments: " + tracedArm.getSegments().size());
        return character;
    }

    private static void addFaceComposition(Asset character) {
        Part face = new Part("face", "Face");
        Shape eye = new Shape("eye");
        eye.addCurve(GeometryFactory.ellipse("eye-c", 120, 60, 18, 12)); // direct parametric
        eye.setStyle(style("#222", "#fff", 1.5));
        Shape pupil = new Shape("pupil");
        pupil.addCurve(GeometryFactory.circle("pupil-c", 124, 62, 5)); // direct parametric
        pupil.setStyle(style("#111", "#111", 1.0));

        ShapeComposition comp = new ShapeComposition();
        comp.addShape(eye); comp.addShape(pupil);
        comp.addRelation(new ClipRelation(pupil, eye)); // pupil clipped by eye (shape relation)
        comp.addRelation(new LayerRelation(pupil, 2));
        comp.addRelation(new BooleanRelation(eye, BooleanOp.UNION, pupil));
        face.setComposition(comp); face.addShape(eye); face.addShape(pupil);
        character.addPart(face);
        CompositionResult composed = comp.compose();
        System.out.println("Composed paths: " + composed.getPaths().size());
        System.out.println("Composition has clip relation: " + composed.toSvgFragment("  ").contains("clipPath"));
        System.out.println("Composition valid: " + comp.validate());
    }

    private static void addAnimation(Asset character) {
        AssetAnimation anim = new AssetAnimation("anim1", "Wave");
        Snapshot a = new Snapshot("s1", "arm down"); a.capture("shoulder.rot", 0);
        Snapshot b = new Snapshot("s2", "arm up"); b.capture("shoulder.rot", 45);
        anim.addSnapshot(a); anim.addSnapshot(b);
        anim.addTransition(new Transition("t1", a, b, 300, "ease-in-out", "onClick"));
        character.setAnimation(anim);
    }

    private static Scene buildScene(Project project, Asset character) {
        Storyboard board = new Storyboard("sb1");
        StoryboardSection section = new StoryboardSection("sec1", "Intro", 1);
        section.addNode(new SectionNode("n1", "Wave", "beat", 0.0));
        section.setNotes("Character waves.");
        board.addSection(section);
        Scene scene = new Scene("scene1", "Main");
        scene.setStoryboard(board);
        scene.addLayer(new SceneLayer(new AssetRef(character.getId(), project.getAssetLibrary().getId())));
        project.addScene(scene);
        return scene;
    }

    private static void runUndoRedoDemo(EditorSession session, Asset character) {
        Rig rig = (Rig) character.getDeformer();
        Joint elbow = null;
        for (Joint j : rig.getDefinition().getJoints()) {
            if (j.getType() == JointType.HINGE && j.getId().startsWith("joint-")) { elbow = j; break; }
        }
        if (elbow == null) throw new IllegalStateException("Elbow joint not found");
        System.out.println("Undo stack size before extra move: " + session.getHistory().undoSize());
        session.dispatch(new svgstudio.editing.MoveJointCommand(elbow, 15, 65));
        System.out.println("Undo stack size after move: " + session.getHistory().undoSize());
        session.undo();
        System.out.println("Elbow after undo: " + elbow.getX() + "," + elbow.getY());
        session.redo();
        System.out.println("Elbow after redo: " + elbow.getX() + "," + elbow.getY());
    }

    private static Style style(String stroke, String fill, double width) {
        Style s = new Style(); s.setStroke(stroke); s.setFill(fill); s.setStrokeWidth(width); return s;
    }
}
