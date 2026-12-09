package hotel.model;

public final class Confirmed extends BookingState {
    public String label() { return "CONFIRMED"; }
    public boolean earnsRevenue() { return true; }
    @Override public BookingState checkIn() { return new CheckedIn(); }
    @Override public BookingState cancel() { return new Cancelled(); }
    @Override public BookingState noShow() { return new NoShow(); }
}

