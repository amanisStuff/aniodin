package svgstudio.editing;

public interface Command {
    String label();
    void execute();
    void undo();
    default boolean mergeWith(Command next) { return false; }
}
