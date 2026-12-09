package svgstudio.scene;

import svgstudio.project.Asset;
import svgstudio.project.AssetLibrary;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Scene {
    private final String id;
    private String name;
    private Storyboard storyboard;
    private final List<SceneLayer> layers = new ArrayList<>();

    public Scene(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public Storyboard getStoryboard() { return storyboard; }
    public void setStoryboard(Storyboard storyboard) { this.storyboard = storyboard; }
    public List<SceneLayer> getLayers() { return Collections.unmodifiableList(layers); }
    public void addLayer(SceneLayer layer) { layers.add(layer); }

    public String export() {
        return export(null);
    }

    public String export(AssetLibrary library) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" id=\"scene-").append(esc(id))
                .append("\" data-name=\"").append(esc(name)).append("\" width=\"800\" height=\"600\" viewBox=\"0 0 800 600\">\n");
        sb.append("  <title>").append(esc(name)).append("</title>\n");
        if (storyboard != null) {
            sb.append("  <!-- storyboard: ").append(esc(storyboard.getId())).append(" sections=").append(storyboard.getSections().size()).append(" -->\n");
        }
        sb.append("  <g id=\"layers\">\n");
        for (int i = 0; i < layers.size(); i++) {
            SceneLayer layer = layers.get(i);
            if (!layer.isVisibility()) continue;
            sb.append("    <g id=\"layer-").append(i).append("\"");
            if (layer.getTransform() != null && !layer.getTransform().isEmpty()) {
                sb.append(" transform=\"").append(esc(layer.getTransform())).append("\"");
            }
            if (layer.getOpacity() < 1.0) sb.append(" opacity=\"").append(fmt(layer.getOpacity())).append("\"");
            sb.append(">\n");
            Asset asset = layer.getAssetRef() != null ? layer.getAssetRef().resolve(library) : null;
            if (asset != null) {
                sb.append(asset.toSvgFragment("      "));
            } else {
                String ref = layer.getAssetRef() == null ? "null" : layer.getAssetRef().getAssetId();
                sb.append("      <!-- unresolved asset ref: ").append(esc(ref)).append(" -->\n");
            }
            sb.append("    </g>\n");
        }
        sb.append("  </g>\n");
        sb.append("</svg>\n");
        return sb.toString();
    }

    private static String esc(String s){ return s==null?"":s.replace("&","&amp;").replace("\"","&quot;").replace("<","&lt;").replace(">","&gt;"); }
    private static String fmt(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9) return Long.toString(Math.round(v));
        String s = String.format(java.util.Locale.US, "%.4f", v);
        int end = s.length();
        while (end > 2 && s.charAt(end - 1) == '0') end--;
        if (s.charAt(end - 1) == '.') end--;
        return s.substring(0, end);
    }
}
