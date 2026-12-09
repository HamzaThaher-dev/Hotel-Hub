package hotel.command;

import hotel.model.*;
import hotel.service.Desk;
public final class CheckOutCommand extends BookingCommand {
    public CheckOutCommand(Desk desk, Booking booking) { super(desk, booking); }
    protected void apply() { desk.checkOut(booking); }
    protected void reverse(BookingState previous) { desk.undoCheckOut(booking, previous); }
}

