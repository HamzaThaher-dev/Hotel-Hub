package hotel.model;

import hotel.pricing.*;
import hotel.payment.Receipt;
import java.util.UUID;
public final class Booking {
    private final String id = UUID.randomUUID().toString();
    private final Guest guest;
    private final Room room;
    private final DateRange dates;
    private final String requests;
    private final PriceCalculator extras;
    private final Money total;
    private BookingState state = new Pending();
    private Receipt receipt;
    private Money refund = Money.ZERO;
    private Booking(Builder b, PricingPolicy policy) {
        guest = b.guest; room = b.room; dates = new DateRange(b.start, b.end);
        requests = b.requests; extras = b.extras;
        total = policy.quote(extras.subtotal(room, dates.nights()), dates, guest);
    }
    public String id() { return id; }
    public Guest guest() { return guest; }
    public Room room() { return room; }
    public DateRange dates() { return dates; }
    public String requests() { return requests; }
    public Money total() { return total; }
    public BookingState state() { return state; }
    public Receipt receipt() { return receipt; }
    public Money refund() { return refund; }
    public void transition(BookingState next) { state = next; }
    public void paid(Receipt result) { receipt = result; }
    public void refunded(Money amount) { refund = amount; }
    public static final class Builder {
        private Guest guest;
        private Room room;
        private java.time.LocalDate start, end;
        private String requests = "";
        private PriceCalculator extras = new RoomCharge();
        public Builder guest(Guest value) { guest = value; return this; }
        public Builder room(Room value) { room = value; return this; }
        public Builder dates(java.time.LocalDate first, java.time.LocalDate last) { start = first; end = last; return this; }
        public Builder requests(String text) { requests = text; return this; }
        public Builder extraBed() { extras = new ExtraBed(extras); return this; }
        public Builder airportPickup() { extras = new AirportPickup(extras); return this; }
        public Builder lateCheckout() { extras = new LateCheckout(extras); return this; }
        public Booking build(PricingPolicy policy) {
            if (guest == null || room == null || policy == null) throw new HotelException("Guest, room and pricing policy are required");
            return new Booking(this, policy);
        }
    }
}

