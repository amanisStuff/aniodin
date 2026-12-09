package svgstudio.project;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BooleanRelation implements ShapeRelation {
    private final Shape target;
    private final BooleanOp operation;
    private final List<Shape> operands = new ArrayList<>();

    public BooleanRelation(Shape target, BooleanOp operation, Shape... others) {
        this.target = target;
        this.operation = operation;
        this.operands.add(target);
        this.operands.addAll(Arrays.asList(others));
    }
    @Override public Shape getTarget() { return target; }
    public BooleanOp getOperation() { return operation; }
    public List<Shape> getOperands() { return Collections.unmodifiableList(operands); }
    @Override public void compose() { /* non-destructive boolean; recomputed on demand */ }
}
