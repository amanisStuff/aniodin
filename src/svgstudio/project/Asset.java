package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Asset {
    private final String id;
    private String name;
    private String type; // character/object/prop
    private String origin;
    private final List<Asset> childAssets = new ArrayList<>();
    private final List<Part> parts = new ArrayList<>();
    private Deformer deformer; // rig or deform box/polygon
    private svgstudio.animation.AssetAnimation animation;

    public Asset(String id, String name, String type) {
        this.id = id; this.name = name; this.type = type;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public List<Asset> getChildAssets() { return Collections.unmodifiableList(childAssets); }
    public void addChildAsset(Asset asset) { childAssets.add(asset); }

    public List<Part> getParts() { return Collections.unmodifiableList(parts); }
    public void addPart(Part part) { parts.add(part); }

    public Deformer getDeformer() { return deformer; }
    public void setDeformer(Deformer deformer) { this.deformer = deformer; }

    public svgstudio.animation.AssetAnimation getAnimation() { return animation; }
    public void setAnimation(svgstudio.animation.AssetAnimation animation) { this.animation = animation; }

    public void saveToLibrary() { /* handled by AssetLibrary */ }

    public String toSvgFragment(String indent) {
        String pad = indent == null ? "" : indent;
        StringBuilder sb = new StringBuilder();
        sb.append(pad).append("<g id=\"asset-").append(esc(id)).append("\" data-name=\"").append(esc(name))
                .append("\" data-type=\"").append(esc(type)).append("\">\n");
        for (Asset child : childAssets) sb.append(child.toSvgFragment(pad + "  "));
        for (Part p : parts) sb.append(p.toSvgFragment(pad + "  "));
        sb.append(pad).append("</g>\n");
        return sb.toString();
    }
    private static String esc(String s){ return s==null?"":s.replace("&","&amp;").replace("\"","&quot;").replace("<","&lt;").replace(">","&gt;"); }
}
