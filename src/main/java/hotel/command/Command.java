package hotel.command;

public interface Command { void execute(); void undo(); String description(); }

