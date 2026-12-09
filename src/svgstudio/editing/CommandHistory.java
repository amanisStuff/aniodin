package svgstudio.editing;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private CompositeCommand pendingTransaction;
    private int transactionDepth = 0;

    public void push(Command command) {
        if (command == null) return;
        command.execute();
        if (transactionDepth > 0 && pendingTransaction != null) {
            pendingTransaction.add(command);
        } else {
            // try merge with top
            Command top = undoStack.peek();
            if (top != null && top.mergeWith(command)) {
                // merged into top; top already represents executed state
            } else {
                undoStack.push(command);
            }
            redoStack.clear();
        }
    }

    public void undo() {
        if (undoStack.isEmpty()) return;
        Command cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
    }

    public void redo() {
        if (redoStack.isEmpty()) return;
        Command cmd = redoStack.pop();
        cmd.execute();
        undoStack.push(cmd);
    }

    public void beginTransaction(String label) {
        if (transactionDepth == 0) pendingTransaction = new CompositeCommand(label);
        transactionDepth++;
    }

    public void endTransaction() {
        if (transactionDepth == 0) return;
        transactionDepth--;
        if (transactionDepth == 0 && pendingTransaction != null) {
            CompositeCommand tx = pendingTransaction;
            pendingTransaction = null;
            if (!tx.getChildren().isEmpty()) {
                undoStack.push(tx);
                redoStack.clear();
            }
        }
    }

    public void clear() { undoStack.clear(); redoStack.clear(); pendingTransaction = null; transactionDepth = 0; }
    public int undoSize() { return undoStack.size(); }
    public int redoSize() { return redoStack.size(); }
}
