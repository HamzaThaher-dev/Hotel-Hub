package hotel.command;

import hotel.model.*;
import hotel.service.Desk;
public final class CheckInCommand extends BookingCommand {
    public CheckInCommand(Desk desk, Booking booking) { super(desk, booking); }
    protected void apply() { desk.checkIn(booking); }
    protected void reverse(BookingState previous) { desk.undoCheckIn(booking, previous); }
}

