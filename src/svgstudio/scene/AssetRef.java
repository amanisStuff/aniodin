package svgstudio.scene;

import svgstudio.project.Asset;
import svgstudio.project.AssetLibrary;

public class AssetRef {
    private final String assetId;
    private final String libraryId;

    public AssetRef(String assetId, String libraryId) { this.assetId = assetId; this.libraryId = libraryId; }
    public String getAssetId() { return assetId; }
    public String getLibraryId() { return libraryId; }

    public Asset resolve(AssetLibrary library) {
        if (library == null) return null;
        for (Asset a : library.listAssets()) {
            if (a.getId().equals(assetId)) return a;
        }
        return null;
    }
}
