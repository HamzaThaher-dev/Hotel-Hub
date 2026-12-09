package hotel.model;

public final class Cancelled extends BookingState {
    public String label() { return "CANCELLED"; }
    public boolean reservesDates() { return false; }

}

