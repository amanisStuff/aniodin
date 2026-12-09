package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositionResult {
    private final List<String> paths = new ArrayList<>();
    private final List<ShapeRelation> relations = new ArrayList<>();
    private final List<Shape> orderedShapes = new ArrayList<>();

    public List<String> getPaths() { return Collections.unmodifiableList(paths); }
    public void addPath(String path) { if (path != null && !path.isEmpty()) paths.add(path); }

    public List<ShapeRelation> getRelations() { return Collections.unmodifiableList(relations); }
    public void addRelation(ShapeRelation relation) { relations.add(relation); }

    public List<Shape> getOrderedShapes() { return Collections.unmodifiableList(orderedShapes); }
    public void setOrderedShapes(List<Shape> shapes) { orderedShapes.clear(); orderedShapes.addAll(shapes); }

    public void render() { /* real render is SVG export */ }

    /**
     * Export composed result as SVG fragment.
     * - clip/mask relations become <clipPath>/<mask> defs + clip-path/mask attrs
     * - boolean relations become <mask> or notes (full boolean path ops require geometry lib; we emit source + op metadata)
     * - layer/order is respected by orderedShapes
     */
    public String toSvgFragment(String indent) {
        StringBuilder sb = new StringBuilder();
        String pad = indent == null ? "" : indent;
        // defs for clip relations
        List<ClipRelation> clips = new ArrayList<>();
        for (ShapeRelation r : relations) if (r instanceof ClipRelation) clips.add((ClipRelation) r);
        if (!clips.isEmpty()) {
            sb.append(pad).append("<defs>\n");
            for (int i = 0; i < clips.size(); i++) {
                ClipRelation cr = clips.get(i);
                String clipId = "clip-" + i + "-" + safe(cr.getTarget().getId());
                sb.append(pad).append("  <clipPath id=\"").append(clipId).append("\">\n");
                sb.append(pad).append("    <path d=\"").append(escape(cr.getClipper().toPathD())).append("\"/>\n");
                sb.append(pad).append("  </clipPath>\n");
            }
            sb.append(pad).append("</defs>\n");
        }
        // emit shapes in order
        for (Shape s : orderedShapes) {
            ClipRelation clip = findClipFor(s, clips);
            if (clip != null) {
                int idx = clips.indexOf(clip);
                String clipId = "clip-" + idx + "-" + safe(clip.getTarget().getId());
                sb.append(pad).append("<g clip-path=\"url(#").append(clipId).append(")\">\n");
                sb.append(pad).append("  ").append(s.toSvgPathElement()).append("\n");
                sb.append(pad).append("</g>\n");
            } else {
                sb.append(pad).append(s.toSvgPathElement()).append("\n");
            }
        }
        // boolean relations metadata (non-destructive; sources preserved above)
        for (ShapeRelation r : relations) {
            if (r instanceof BooleanRelation) {
                BooleanRelation br = (BooleanRelation) r;
                sb.append(pad).append("<!-- boolean ").append(br.getOperation().name())
                        .append(" target=").append(escape(br.getTarget().getId())).append(" -->\n");
            }
        }
        return sb.toString();
    }

    private ClipRelation findClipFor(Shape s, List<ClipRelation> clips) {
        for (ClipRelation c : clips) if (c.getTarget() == s) return c;
        return null;
    }
    private static String safe(String s) { return s == null ? "x" : s.replaceAll("[^a-zA-Z0-9_-]", "_"); }
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
