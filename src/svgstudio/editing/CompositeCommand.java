package svgstudio.editing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositeCommand implements Command {
    private final String label;
    private final List<Command> children = new ArrayList<>();

    public CompositeCommand(String label) { this.label = label; }
    public void add(Command cmd) { children.add(cmd); }
    public List<Command> getChildren() { return Collections.unmodifiableList(children); }

    @Override public String label() { return label; }
    @Override public void execute() { for (Command c : children) c.execute(); }
    @Override public void undo() {
        for (int i = children.size() - 1; i >= 0; i--) children.get(i).undo();
    }
}
