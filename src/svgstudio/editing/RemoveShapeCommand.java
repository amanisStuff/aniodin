package svgstudio.editing;

import svgstudio.project.Part;
import svgstudio.project.Shape;

public class RemoveShapeCommand implements Command {
    private final Part part;
    private final Shape shape;
    private int index = -1;

    public RemoveShapeCommand(Part part, Shape shape) { this.part = part; this.shape = shape; }
    @Override public String label() { return "Remove shape"; }
    @Override public void execute() {
        index = part.getShapes().indexOf(shape);
        part.removeShape(shape);
    }
    @Override public void undo() {
        if (index < 0 || index > part.getShapes().size()) part.addShape(shape);
        else part.insertShape(index, shape);
    }
}
