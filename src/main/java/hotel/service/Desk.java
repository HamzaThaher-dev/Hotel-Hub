package hotel.service;

import hotel.events.*;
import hotel.model.*;
import hotel.payment.*;
import hotel.pricing.*;
import hotel.repository.BookingRepository;
import java.time.*;
import java.util.*;
public final class Desk {
    private final BookingRepository bookings;
    private final Map<Integer,Room> rooms;
    private final Map<Membership,RefundPolicy> refunds;
    private final EventBus events;
    private final Housekeeping housekeeping;
    private final Clock clock;
    private PricingPolicy pricing;
    private PaymentGateway provider;
    public Desk(BookingRepository bookings, Map<Integer,Room> rooms, Map<Membership,RefundPolicy> refunds,
                EventBus events, Housekeeping housekeeping, Clock clock, PricingPolicy pricing, PaymentGateway provider) {
        this.bookings = bookings; this.rooms = Map.copyOf(rooms); this.refunds = Map.copyOf(refunds);
        this.events = events; this.housekeeping = housekeeping; this.clock = clock; this.pricing = pricing; this.provider = provider;
    }
    public void pricing(PricingPolicy policy) { pricing = Objects.requireNonNull(policy); }
    public void provider(PaymentGateway gateway) { provider = Objects.requireNonNull(gateway); }
    public LocalDate today() { return LocalDate.now(clock); }
    public Room room(int number) {
        Room room = rooms.get(number);
        if (room == null) throw new HotelException("Unknown room " + number);
        return room;
    }
    public Booking prepare(Booking.Builder builder) { return builder.build(pricing); }
    private void available(Booking b) {
        b.room().ensureBookable();
        for (Booking other : bookings.all())
            if (other != b && other.room().number() == b.room().number() && other.state().reservesDates()
                    && other.dates().overlaps(b.dates())) throw new HotelException("Room not available for those dates");
    }
    private void event(Booking b, String action) { events.publish(new BookingEvent(b, action)); }
    public void create(Booking b) { available(b); bookings.add(b); event(b, "CREATE"); }
    public void uncreate(Booking b) { bookings.remove(b); event(b, "UNDO_CREATE"); }
    public void pay(Booking b) {
        BookingState next = b.state().pay();
        String transaction = provider.charge(b.id(), b.total());
        b.paid(new Receipt(provider, transaction));
        b.transition(next); event(b, "PAY");
    }
    public void checkIn(Booking b) {
        BookingState next = b.state().checkIn();
        if (!today().equals(b.dates().start())) throw new HotelException("Check-in must be on " + b.dates().start());
        b.room().change(RoomStatus.AVAILABLE, RoomStatus.OCCUPIED);
        b.transition(next); event(b, "CHECK_IN");
    }
    public void checkOut(Booking b) {
        BookingState next = b.state().checkOut();
        b.room().change(RoomStatus.OCCUPIED, RoomStatus.DIRTY);
        b.transition(next); event(b, "CHECK_OUT");
    }
    public void cancel(Booking b) {
        BookingState next = b.state().cancel();
        Money amount = b.receipt() == null ? Money.ZERO : refunds.get(b.guest().membership()).refund(b, today());
        if (amount.amount().signum() > 0) b.receipt().refund(amount);
        b.refunded(amount); b.transition(next); event(b, "CANCEL");
    }
    public void noShow(Booking b) {
        BookingState next = b.state().noShow();
        if (today().isBefore(b.dates().start())) throw new HotelException("Too early to mark no-show");
        b.transition(next); event(b, "NO_SHOW");
    }
    public void undoCheckIn(Booking b, BookingState previous) {
        b.room().change(RoomStatus.OCCUPIED, RoomStatus.AVAILABLE);
        b.transition(previous); event(b, "UNDO_CHECK_IN");
    }
    public void undoCheckOut(Booking b, BookingState previous) {
        if (!housekeeping.awaitingCleaning(b)) throw new HotelException("Room has already been cleaned");
        b.room().change(RoomStatus.DIRTY, RoomStatus.OCCUPIED);
        b.transition(previous); event(b, "UNDO_CHECK_OUT");
    }
    public void undoCancel(Booking b, BookingState previous) {
        if (b.refund().amount().signum() > 0) throw new HotelException("A refunded cancellation cannot be undone");
        available(b); b.transition(previous); event(b, "UNDO_CANCEL");
    }
}

