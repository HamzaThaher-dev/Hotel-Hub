package hotel.model;

public final class CheckedIn extends BookingState {
    public String label() { return "CHECKED_IN"; }
    public boolean earnsRevenue() { return true; }
    @Override public BookingState checkOut() { return new CheckedOut(); }
}

