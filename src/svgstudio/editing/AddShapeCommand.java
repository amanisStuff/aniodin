package svgstudio.editing;

import svgstudio.project.Part;
import svgstudio.project.Shape;

public class AddShapeCommand implements Command {
    private final Part part;
    private final Shape shape;

    public AddShapeCommand(Part part, Shape shape) { this.part = part; this.shape = shape; }
    @Override public String label() { return "Add shape"; }
    @Override public void execute() { part.addShape(shape); }
    @Override public void undo() { part.removeShape(shape); }
}
