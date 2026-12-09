package hotel.command;

import hotel.model.*;
import hotel.service.Desk;
public final class CreateBookingCommand extends BookingCommand {
    public CreateBookingCommand(Desk desk, Booking booking) { super(desk, booking); }
    protected void apply() { desk.create(booking); }
    protected void reverse(BookingState previous) { desk.uncreate(booking); }
}

