package svgstudio.editing;

import svgstudio.project.Project;

public class EditorSession {
    private final Project project;
    private final CommandHistory history = new CommandHistory();
    private Object selection;

    public EditorSession(Project project) { this.project = project; }
    public Project getProject() { return project; }
    public CommandHistory getHistory() { return history; }
    public Object getSelection() { return selection; }
    public void setSelection(Object selection) { this.selection = selection; }

    public void dispatch(Command command) { history.push(command); }
    public void undo() { history.undo(); }
    public void redo() { history.redo(); }
}
