package hotel.command;

import hotel.model.HotelException;
import java.util.*;
import java.util.function.Consumer;
public final class CommandHistory {
    private final Deque<Command> done = new ArrayDeque<>(), undone = new ArrayDeque<>();
    private final Consumer<String> audit;
    public CommandHistory(Consumer<String> audit) { this.audit = audit; }
    public void execute(Command command) {
        command.execute(); done.push(command); undone.clear(); audit.accept("EXECUTE " + command.description());
    }
    public void undo() {
        if (done.isEmpty()) throw new HotelException("Nothing to undo");
        Command command = done.peek();
        try { command.undo(); }
        catch (HotelException e) { audit.accept("UNDO REFUSED " + command.description() + ": " + e.getMessage()); throw e; }
        undone.push(done.pop()); audit.accept("UNDO " + command.description());
    }
    public void redo() {
        if (undone.isEmpty()) throw new HotelException("Nothing to redo");
        Command command = undone.peek(); command.execute();
        done.push(undone.pop()); audit.accept("REDO " + command.description());
    }
}

