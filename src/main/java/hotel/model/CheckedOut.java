package hotel.model;

public final class CheckedOut extends BookingState {
    public String label() { return "CHECKED_OUT"; }
    public boolean earnsRevenue() { return true; }

}

