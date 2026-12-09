package hotel.command;

import hotel.model.*;
import hotel.service.Desk;
public final class CancelBookingCommand extends BookingCommand {
    public CancelBookingCommand(Desk desk, Booking booking) { super(desk, booking); }
    protected void apply() { desk.cancel(booking); }
    protected void reverse(BookingState previous) { desk.undoCancel(booking, previous); }
}

