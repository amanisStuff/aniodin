code = r"""package svgstudio.app;

import svgstudio.editing.AddShapeCommand;
import svgstudio.editing.RemoveShapeCommand;
import svgstudio.editing.EditorSession;
import svgstudio.project.*;
import svgstudio.scene.*;
import svgstudio.animation.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class SwingApp {

    enum Tool { FREEHAND, LINE, RECT, ELLIPSE }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingApp().start());
    }

    private final Project project = new Project("p1", "Untitled");
    private final EditorSession session = new EditorSession(project);
    private final Asset asset = new Asset("asset-1", "Asset 1", "object");
    private final Part part = new Part("part-1", "Layer 1");
    private final Scene scene = new Scene("scene-1", "Scene 1");
    private Tool tool = Tool.FREEHAND;
    private final JLabel status = new JLabel();

    // tool options
    private final JSpinner strokeWidthSpinner = new JSpinner(new SpinnerNumberModel(2.0, 0.5, 20.0, 0.5));
    private final JTextField strokeField = new JTextField("#1f1f1f", 8);
    private final JTextField fillField = new JTextField("none", 8);
    private final JSpinner epsilonSpinner = new JSpinner(new SpinnerNumberModel(2.0, 0.2, 20.0, 0.2));
    private final JSpinner maxPointsSpinner = new JSpinner(new SpinnerNumberModel(40, 4, 200, 1));

    private final DefaultListModel<String> layerModel = new DefaultListModel<>();
    private final JList<String> layerList = new JList<>(layerModel);
    private final DefaultListModel<String> snapshotModel = new DefaultListModel<>();
    private final JList<String> snapshotList = new JList<>(snapshotModel);

    private CanvasPanel canvas;

    private void start() {
        asset.addPart(part);
        project.getAssetLibrary().addAsset(asset);
        scene.addLayer(new SceneLayer(new AssetRef(asset.getId(), project.getAssetLibrary().getId())));
        project.addScene(scene);
        seedShapeLibrary();

        JFrame frame = new JFrame("SVG Studio (Swing) - Curve-first");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        canvas = new CanvasPanel();
        frame.add(buildLeftToolbar(), BorderLayout.WEST);
        frame.add(canvas, BorderLayout.CENTER);
        frame.add(buildRightSide(), BorderLayout.EAST);
        frame.add(buildBottom(), BorderLayout.SOUTH);

        refreshAll();
        frame.setSize(1280, 760);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void seedShapeLibrary() {
        project.getShapeLibrary().addBasicShape(makeRectTemplate());
        project.getShapeLibrary().addBasicShape(makeEllipseTemplate());
        project.getShapeLibrary().addBasicShape(makeLineTemplate());
    }

    private svgstudio.project.Shape makeRectTemplate() {
        svgstudio.project.Shape s = new svgstudio.project.Shape("rect-template");
        s.addCurve(GeometryFactory.rectangle("rect", 0, 0, 80, 50));
        s.setStyle(defaultStyle());
        return s;
    }
    private svgstudio.project.Shape makeEllipseTemplate() {
        svgstudio.project.Shape s = new svgstudio.project.Shape("ellipse-template");
        s.addCurve(GeometryFactory.ellipse("ellipse", 40, 25, 40, 25));
        s.setStyle(defaultStyle());
        return s;
    }
    private svgstudio.project.Shape makeLineTemplate() {
        svgstudio.project.Shape s = new svgstudio.project.Shape("line-template");
        s.addCurve(GeometryFactory.line("line", 0, 0, 80, 0));
        s.setStyle(defaultStyle());
        return s;
    }

    private JToolBar buildLeftToolbar() {
        JToolBar bar = new JToolBar(JToolBar.VERTICAL);
        bar.setFloatable(false);
        bar.setBorder(BorderFactory.createTitledBorder("Tools"));
        ButtonGroup group = new ButtonGroup();
        bar.add(toolButton("Freehand", Tool.FREEHAND, group, true));
        bar.add(toolButton("Line", Tool.LINE, group, false));
        bar.add(toolButton("Rectangle", Tool.RECT, group, false));
        bar.add(toolButton("Ellipse", Tool.ELLIPSE, group, false));
        bar.addSeparator();
        JButton undo = new JButton("Undo");
        undo.setAlignmentX(Component.LEFT_ALIGNMENT);
        undo.addActionListener(e -> { session.undo(); refreshAll(); });
        JButton redo = new JButton("Redo");
        redo.setAlignmentX(Component.LEFT_ALIGNMENT);
        redo.addActionListener(e -> { session.redo(); refreshAll(); });
        JButton clear = new JButton("Clear");
        clear.setAlignmentX(Component.LEFT_ALIGNMENT);
        clear.addActionListener(e -> clearAll());
        JButton export = new JButton("Export SVG");
        export.setAlignmentX(Component.LEFT_ALIGNMENT);
        export.addActionListener(e -> exportSvg());
        bar.add(undo); bar.add(redo); bar.add(clear); bar.add(export);
        return bar;
    }

    private JToggleButton toolButton(String label, Tool t, ButtonGroup group, boolean selected) {
        JToggleButton b = new JToggleButton(label, selected);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(140, 36));
        b.addActionListener(e -> { tool = t; refreshAll(); });
        group.add(b);
        return b;
    }

    private JComponent buildRightSide() {
        JPanel layersPanel = new JPanel(new BorderLayout());
        layersPanel.setBorder(BorderFactory.createTitledBorder("Layers"));
        layersPanel.setPreferredSize(new Dimension(170, 0));
        layerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        layersPanel.add(new JScrollPane(layerList), BorderLayout.CENTER);
        JButton deleteBtn = new JButton("Delete selected");
        deleteBtn.addActionListener(e -> deleteSelectedShape());
        layersPanel.add(deleteBtn, BorderLayout.SOUTH);

        JPanel options = buildToolOptionsPanel();
        JPanel library = buildShapeLibraryPanel();

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, options, library);
        rightSplit.setResizeWeight(0.55);
        rightSplit.setDividerLocation(320);

        JPanel right = new JPanel(new BorderLayout());
        right.add(layersPanel, BorderLayout.WEST);
        right.add(rightSplit, BorderLayout.CENTER);
        right.setPreferredSize(new Dimension(430, 0));
        return right;
    }

    private JPanel buildToolOptionsPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Tool options"));

        p.add(row("Stroke", strokeField));
        p.add(row("Fill", fillField));
        p.add(row("Stroke width", strokeWidthSpinner));
        p.add(Box.createVerticalStrut(8));
        p.add(sectionLabel("Freehand (traced)"));
        p.add(row("Simplify epsilon", epsilonSpinner));
        p.add(row("Max points", maxPointsSpinner));
        p.add(Box.createVerticalStrut(8));
        JLabel hint = new JLabel("<html><small>Freehand: traced via RDP + cubic fit.<br/>Line/Rect/Ellipse: direct geometry (no tracing).</small></html>");
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(hint);
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildShapeLibraryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Shape library"));
        DefaultListModel<String> libModel = new DefaultListModel<>();
        libModel.addElement("Line (direct)");
        libModel.addElement("Rectangle (direct)");
        libModel.addElement("Ellipse (direct)");
        libModel.addElement("Circle (direct)");
        libModel.addElement("rect-template");
        libModel.addElement("ellipse-template");
        libModel.addElement("line-template");
        JList<String> libList = new JList<>(libModel);
        p.add(new JScrollPane(libList), BorderLayout.CENTER);

        JButton insert = new JButton("Insert / Use");
        insert.addActionListener(e -> {
            String sel = libList.getSelectedValue();
            if (sel == null) return;
            handleLibraryAction(sel);
        });
        p.add(insert, BorderLayout.SOUTH);
        return p;
    }

    private void handleLibraryAction(String sel) {
        if (sel.startsWith("Line")) { tool = Tool.LINE; }
        else if (sel.startsWith("Rectangle")) { tool = Tool.RECT; }
        else if (sel.startsWith("Ellipse") || sel.startsWith("Circle")) { tool = Tool.ELLIPSE; }
        else {
            svgstudio.project.Shape inst = project.getShapeLibrary().insert(sel);
            if (inst != null) {
                inst.setTransform("translate(40,40)");
                inst.setStyle(currentStyle());
                session.dispatch(new AddShapeCommand(part, inst));
            }
        }
        refreshAll();
    }

    private JPanel row(String label, JComponent comp) {
        JPanel r = new JPanel(new BorderLayout(6,0));
        r.setMaximumSize(new Dimension(400, 30));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        r.add(new JLabel(label), BorderLayout.WEST);
        r.add(comp, BorderLayout.CENTER);
        return r;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    private JComponent buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel snap = new JPanel(new BorderLayout());
        snap.setBorder(BorderFactory.createTitledBorder("Snapshot timeline / strip"));
        snap.setPreferredSize(new Dimension(0, 110));
        snapshotList.setVisibleRowCount(2);
        snapshotList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        snap.add(new JScrollPane(snapshotList), BorderLayout.CENTER);

        JPanel snapBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton capture = new JButton("Capture snapshot");
        capture.addActionListener(e -> captureSnapshot());
        snapBtns.add(capture);
        snapBtns.add(new JLabel("(PowerPoint-inspired snapshots / states)"));
        snap.add(snapBtns, BorderLayout.NORTH);

        bottom.add(snap, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        bottom.add(status, BorderLayout.SOUTH);
        return bottom;
    }

    private void captureSnapshot() {
        if (asset.getAnimation() == null) {
            asset.setAnimation(new AssetAnimation("anim-1", "Animation 1"));
        }
        int n = asset.getAnimation().getSnapshots().size() + 1;
        Snapshot s = new Snapshot("snap-" + n, "Snapshot " + n);
        s.capture("shapeCount", part.getShapes().size());
        asset.getAnimation().addSnapshot(s);
        refreshAll();
    }

    private void deleteSelectedShape() {
        int idx = layerList.getSelectedIndex();
        if (idx < 0 || idx >= part.getShapes().size()) return;
        svgstudio.project.Shape s = part.getShapes().get(idx);
        session.dispatch(new RemoveShapeCommand(part, s));
        refreshAll();
    }

    private void clearAll() {
        List<svgstudio.project.Shape> copy = new ArrayList<>(part.getShapes());
        for (svgstudio.project.Shape s : copy) part.removeShape(s);
        session.getHistory().clear();
        refreshAll();
    }

    private void exportSvg() {
        try {
            File dir = new File("out");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "scene.svg");
            String svg = scene.export(project.getAssetLibrary());
            Files.write(file.toPath(), svg.getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(canvas, "Exported: " + file.getAbsolutePath());
            refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(canvas, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAll() {
        layerModel.clear();
        List<svgstudio.project.Shape> shapes = part.getShapes();
        for (int i = 0; i < shapes.size(); i++) {
            svgstudio.project.Shape s = shapes.get(i);
            String kind = s.getCurves().isEmpty() ? "empty" : (s.getCurves().get(0).getId());
            layerModel.addElement((i+1) + ". " + s.getId() + " (" + kind + ")");
        }
        snapshotModel.clear();
        if (asset.getAnimation() != null) {
            for (Snapshot sn : asset.getAnimation().getSnapshots()) {
                snapshotModel.addElement(sn.getName() + " [" + sn.getAssetPoseCurveValues().get("shapeCount") + " shapes]");
            }
        }
        String mode = (tool == Tool.FREEHAND) ? "Freehand (curve-first, traced on release)" : "Direct parametric (no tracing)";
        status.setText("Tool: " + tool + " | " + mode + " | shapes: " + shapes.size()
                + " | undo: " + session.getHistory().undoSize() + " redo: " + session.getHistory().redoSize());
        if (canvas != null) canvas.repaint();
    }

    private Style currentStyle() {
        Style s = new Style();
        s.setStroke(strokeField.getText().trim().isEmpty() ? "#1f1f1f" : strokeField.getText().trim());
        s.setFill(fillField.getText().trim().isEmpty() ? "none" : fillField.getText().trim());
        s.setStrokeWidth(((Number) strokeWidthSpinner.getValue()).doubleValue());
        return s;
    }

    private double currentEpsilon() { return ((Number) epsilonSpinner.getValue()).doubleValue(); }
    private int currentMaxPoints() { return ((Number) maxPointsSpinner.getValue()).intValue(); }

    class CanvasPanel extends JPanel {
        private final List<svgstudio.project.Point> sketch = new ArrayList<>();
        private double startX, startY, curX, curY;
        private boolean dragging;

        CanvasPanel() {
            setBackground(Color.WHITE);
            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    dragging = true; startX = e.getX(); startY = e.getY(); curX = startX; curY = startY;
                    sketch.clear();
                    if (tool == Tool.FREEHAND) sketch.add(new svgstudio.project.Point(startX, startY));
                    repaint();
                }
                @Override public void mouseDragged(MouseEvent e) {
                    if (!dragging) return;
                    curX = e.getX(); curY = e.getY();
                    if (tool == Tool.FREEHAND) {
                        svgstudio.project.Point p = new svgstudio.project.Point(curX, curY);
                        svgstudio.project.Point last = sketch.get(sketch.size()-1);
                        if (p.distance(last) >= 1.0) sketch.add(p);
                    }
                    repaint();
                }
                @Override public void mouseReleased(MouseEvent e) {
                    if (!dragging) return;
                    dragging = false;
                    curX = e.getX(); curY = e.getY();
                    svgstudio.project.Shape shape = buildShape();
                    if (shape != null) {
                        session.dispatch(new AddShapeCommand(part, shape));
                    }
                    sketch.clear();
                    refreshAll();
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private svgstudio.project.Shape buildShape() {
            int n = part.getShapes().size() + 1;
            Style style = currentStyle();
            if (tool == Tool.FREEHAND) {
                if (sketch.size() < 2) return null;
                Curve traced = CurveTracer.traceToCurve("curve-" + n, new ArrayList<>(sketch), currentEpsilon(), currentMaxPoints());
                if (traced.getSegments().isEmpty()) return null;
                svgstudio.project.Shape s = new svgstudio.project.Shape("shape-" + n);
                s.addCurve(traced);
                s.setStyle(style);
                return s;
            }
            double x = Math.min(startX, curX), y = Math.min(startY, curY);
            double w = Math.abs(curX - startX), h = Math.abs(curY - startY);
            if (w < 2 && h < 2 && tool != Tool.LINE) return null;
            svgstudio.project.Shape s = new svgstudio.project.Shape("shape-" + n);
            s.setStyle(style);
            if (tool == Tool.LINE) {
                s.addCurve(GeometryFactory.line("line-" + n, startX, startY, curX, curY));
            } else if (tool == Tool.RECT) {
                s.addCurve(GeometryFactory.rectangle("rect-" + n, x, y, w, h));
            } else if (tool == Tool.ELLIPSE) {
                s.addCurve(GeometryFactory.ellipse("ellipse-" + n, x + w/2.0, y + h/2.0, w/2.0, h/2.0));
            }
            return s;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (svgstudio.project.Shape s : part.getShapes()) drawShape(g2, s);
            if (dragging) {
                g2.setColor(new Color(30, 120, 220));
                g2.setStroke(new BasicStroke(1.5f));
                if (tool == Tool.FREEHAND) {
                    drawSketch(g2, sketch);
                } else {
                    drawPreview(g2);
                }
            }
            g2.dispose();
        }

        private void drawShape(Graphics2D g2, svgstudio.project.Shape s) {
            Style st = s.getStyle();
            Color stroke = parseColor(st != null ? st.getStroke() : "#222222", Color.DARK_GRAY);
            float width = (float) (st != null ? st.getStrokeWidth() : 1.5);
            for (Curve c : s.getCurves()) {
                Path2D path = toPath(c);
                if (st != null && st.getFill() != null && !"none".equalsIgnoreCase(st.getFill())) {
                    g2.setColor(parseColor(st.getFill(), new Color(0,0,0,0)));
                    g2.fill(path);
                }
                g2.setColor(stroke);
                g2.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(path);
            }
        }

        private Path2D toPath(Curve c) {
            Path2D path = new Path2D.Double();
            List<CubicBezierSegment> segs = c.getSegments();
            if (segs.isEmpty()) return path;
            svgstudio.project.Point start = segs.get(0).getP0();
            path.moveTo(start.x, start.y);
            svgstudio.project.Point cur = start;
            for (CubicBezierSegment seg : segs) {
                if (seg.getP0().distance(cur) > 1e-6) path.moveTo(seg.getP0().x, seg.getP0().y);
                path.curveTo(seg.getC1().x, seg.getC1().y, seg.getC2().x, seg.getC2().y, seg.getP3().x, seg.getP3().y);
                cur = seg.getP3();
            }
            if (c.isClosed()) path.closePath();
            return path;
        }

        private void drawSketch(Graphics2D g2, List<svgstudio.project.Point> pts) {
            if (pts.size() < 2) return;
            Path2D path = new Path2D.Double();
            path.moveTo(pts.get(0).x, pts.get(0).y);
            for (int i = 1; i < pts.size(); i++) path.lineTo(pts.get(i).x, pts.get(i).y);
            g2.draw(path);
        }

        private void drawPreview(Graphics2D g2) {
            double x = Math.min(startX, curX), y = Math.min(startY, curY);
            double w = Math.abs(curX - startX), h = Math.abs(curY - startY);
            if (tool == Tool.LINE) g2.drawLine((int)startX,(int)startY,(int)curX,(int)curY);
            else if (tool == Tool.RECT) g2.drawRect((int)x,(int)y,(int)w,(int)h);
            else if (tool == Tool.ELLIPSE) g2.drawOval((int)x,(int)y,(int)w,(int)h);
        }
    }

    private static Style defaultStyle() {
        Style s = new Style();
        s.setStroke("#1f1f1f");
        s.setFill("none");
        s.setStrokeWidth(2.0);
        return s;
    }

    private static Color parseColor(String value, Color fallback) {
        if (value == null || value.equalsIgnoreCase("none")) return fallback;
        try {
            if (value.startsWith("#") && (value.length() == 7 || value.length() == 9)) {
                int r = Integer.parseInt(value.substring(1,3),16);
                int g = Integer.parseInt(value.substring(3,5),16);
                int b = Integer.parseInt(value.substring(5,7),16);
                int a = value.length() == 9 ? Integer.parseInt(value.substring(7,9),16) : 255;
                return new Color(r,g,b,a);
            }
        } catch (Exception ignored) {}
        return fallback;
    }
}
"""
open(r'src/svgstudio/app/SwingApp.java','w',encoding='utf-8').write(code)
print('ok')
