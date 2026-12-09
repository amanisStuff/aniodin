package svgstudio.project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AssetLibrary {
    private final String id;
    private final List<Asset> assets = new ArrayList<>();

    public AssetLibrary(String id) { this.id = id; }
    public String getId() { return id; }
    public List<Asset> listAssets() { return Collections.unmodifiableList(assets); }
    public void addAsset(Asset asset) { if (!assets.contains(asset)) assets.add(asset); }
    public void removeAsset(Asset asset) { assets.remove(asset); }
    public void importLibrary(AssetLibrary source) {
        if (source == null) return;
        for (Asset a : source.assets) addAsset(a);
    }
    public void exportLibrary(AssetLibrary target) {
        if (target == null) return;
        for (Asset a : assets) target.addAsset(a);
    }
}
