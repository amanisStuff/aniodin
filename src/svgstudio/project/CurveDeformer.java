package svgstudio.project;

public class CurveDeformer {
    private final Curve curveRef;
    private final double weight;

    public CurveDeformer(Curve curveRef, double weight) {
        this.curveRef = curveRef; this.weight = weight;
    }
    public Curve getCurveRef() { return curveRef; }
    public double getWeight() { return weight; }

    public void apply() {
        // Planning-level: deform curve by rig/pose influence.
    }
}
