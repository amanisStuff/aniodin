package svgstudio.animation;

import java.util.LinkedHashMap;
import java.util.Map;

public class Snapshot {
    private final String id;
    private final String name;
    private final Map<String, Object> assetPoseCurveValues = new LinkedHashMap<>();

    public Snapshot(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public Map<String, Object> getAssetPoseCurveValues() { return assetPoseCurveValues; }

    public void capture(String key, Object value) { assetPoseCurveValues.put(key, value); }

    public Object restore(String key) { return assetPoseCurveValues.get(key); }
}
