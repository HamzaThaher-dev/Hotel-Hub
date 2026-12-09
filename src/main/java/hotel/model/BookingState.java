package hotel.model;

public abstract class BookingState {
    public abstract String label();
    public boolean reservesDates() { return true; }
    public boolean earnsRevenue() { return false; }
    protected HotelException invalid(String action) {
        return new HotelException("Invalid state transition: cannot " + action + " while " + label());
    }
    public BookingState pay() { throw invalid("pay"); }
    public BookingState checkIn() { throw invalid("checkIn"); }
    public BookingState checkOut() { throw invalid("checkOut"); }
    public BookingState cancel() { throw invalid("cancel"); }
    public BookingState noShow() { throw invalid("noShow"); }
}

