package svgstudio.scene;

public class SceneLayer {
    private final AssetRef assetRef;
    private String transform;
    private boolean visibility = true;

    public SceneLayer(AssetRef assetRef) { this.assetRef = assetRef; }
    public AssetRef getAssetRef() { return assetRef; }
    public String getTransform() { return transform; }
    public void setTransform(String transform) { this.transform = transform; }
    public boolean isVisibility() { return visibility; }
    public void setVisibility(boolean visibility) { this.visibility = visibility; }
}
