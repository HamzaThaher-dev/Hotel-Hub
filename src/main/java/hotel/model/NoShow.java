package hotel.model;

public final class NoShow extends BookingState {
    public String label() { return "NO_SHOW"; }
    public boolean reservesDates() { return false; }

}

