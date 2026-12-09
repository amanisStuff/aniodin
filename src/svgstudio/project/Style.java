package svgstudio.project;

public class Style {
    private String stroke = "#222222";
    private String fill = "none";
    private double opacity = 1.0;
    private double strokeWidth = 1.0;

    public String getStroke() { return stroke; }
    public void setStroke(String stroke) { this.stroke = stroke; }
    public String getFill() { return fill; }
    public void setFill(String fill) { this.fill = fill; }
    public double getOpacity() { return opacity; }
    public void setOpacity(double opacity) { this.opacity = opacity; }
    public double getStrokeWidth() { return strokeWidth; }
    public void setStrokeWidth(double strokeWidth) { this.strokeWidth = strokeWidth; }
}
