package hotel.command;

import hotel.model.*;
import hotel.service.Desk;
public abstract class BookingCommand implements Command {
    protected final Desk desk;
    protected final Booking booking;
    private BookingState before, after;
    protected BookingCommand(Desk desk, Booking booking) { this.desk = desk; this.booking = booking; }
    public String description() { return getClass().getSimpleName() + " " + booking.id(); }
    public final void execute() {
        if (before != null && booking.state() != before) throw new HotelException("Booking changed since undo");
        before = booking.state();
        apply();
        // Preserve the state identity expected by the next command during multi-level redo.
        if (after == null) after = booking.state();
        else booking.transition(after);
    }
    public final void undo() {
        if (booking.state() != after) throw new HotelException("Booking changed since this command");
        reverse(before);
    }
    protected abstract void apply();
    protected abstract void reverse(BookingState previous);
}

