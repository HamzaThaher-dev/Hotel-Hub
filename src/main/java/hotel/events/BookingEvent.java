package hotel.events;

import hotel.model.Booking;
public record BookingEvent(Booking booking, String action) {
    public String description() { return action + " " + booking.id() + " " + booking.state().label(); }
}

