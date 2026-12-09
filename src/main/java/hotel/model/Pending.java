package hotel.model;

public final class Pending extends BookingState {
    public String label() { return "PENDING"; }
    @Override public BookingState pay() { return new Confirmed(); }
    @Override public BookingState cancel() { return new Cancelled(); }
}

