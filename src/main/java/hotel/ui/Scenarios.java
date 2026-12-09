package hotel.ui;

import hotel.command.*;
import hotel.model.*;
import java.time.*;
import java.util.*;
import java.util.function.*;
public final class Scenarios {
    private final Function<Consumer<String>,Hotel> fresh;
    private final Consumer<String> output;
    private int failures;
    public Scenarios(Function<Consumer<String>,Hotel> fresh, Consumer<String> output) {
        this.fresh = fresh; this.output = output;
    }
    private Hotel setup() { return fresh.apply(message -> {}); }
    private LocalDate day(String monthDay) { return LocalDate.parse("2026-" + monthDay); }
    private Booking.Builder request(Hotel h, int room, String start, int nights, Membership level) {
        var guest = new Guest("Ahmad", new Email("ahmad@example.org"), Optional.empty(), level);
        LocalDate first = day(start);
        return new Booking.Builder().guest(guest).room(h.desk().room(room)).dates(first, first.plusDays(nights));
    }
    private Booking create(Hotel h, Booking.Builder builder) {
        Booking b = h.desk().prepare(builder);
        h.history().execute(new CreateBookingCommand(h.desk(), b)); return b;
    }
    private Booking single(Hotel h) { return create(h, request(h, 101, "03-10", 3, Membership.REGULAR)); }
    private Booking suite(Hotel h) {
        return create(h, request(h, 301, "07-01", 8, Membership.GOLD).airportPickup().lateCheckout());
    }
    private String reject(Runnable action) {
        try { action.run(); return "ACCEPTED"; } catch (HotelException e) { return e.getMessage(); }
    }
    private void check(String id, Object actual, String expected) {
        boolean pass = expected.equals(String.valueOf(actual));
        if (!pass) failures++;
        output.accept(id + " | expected " + expected + " | actual " + actual + " | " + (pass ? "PASS" : "FAIL"));
    }
    private void cancel(Hotel h, Booking b) { h.history().execute(new CancelBookingCommand(h.desk(), b)); }
    private String roomAndTask(Hotel h, Booking b) {
        return b.state().label() + "/" + b.room().status() + "/task=" + h.housekeeping().awaitingCleaning(b);
    }
    private void prices() {
        Hotel h = setup();
        check("P1", single(h).total(), "174.00");
        Booking p2 = create(h, request(h, 201, "11-05", 2, Membership.SILVER).extraBed());
        check("P2", p2.total(), "231.42"); check("P3", suite(h).total(), "1702.56");
        h.desk().pricing(h.policies().get("RAMADAN"));
        check("P4", create(h, request(h, 201, "02-15", 3, Membership.REGULAR)).total(), "266.22");
        check("P5", p2.total(), "231.42");
    }
    private void payments() {
        Hotel h = setup(); Booking p1 = single(h);
        h.desk().provider(h.providers().get("PAYFAST")); h.desk().pay(p1);
        check("Y1", p1.state().label(), "CONFIRMED");
        Booking b = create(h, request(h, 301, "11-01", 20, Membership.REGULAR));
        h.desk().provider(h.providers().get("GLOBALPAY"));
        String error = reject(() -> h.desk().pay(b));
        check("Y2", b.total() + "/" + error + "/" + b.state().label(), "3784.50/GlobalPay declined: DECLINED: over limit/PENDING");
        h.desk().provider(h.providers().get("PAYFAST")); h.desk().pay(b);
        check("Y3", b.state().label(), "CONFIRMED");
    }
    private void refunds() {
        String[] dates = {"03-01", "03-06", "03-09", "06-30"};
        String[] amounts = {"174.00", "87.00", "0.00", "1702.56"};
        for (int i = 0; i < dates.length; i++) {
            Hotel h = setup(); Booking b = i == 3 ? suite(h) : single(h);
            h.desk().pay(b); h.clock().date(day(dates[i])); cancel(h,b);
            check("R" + (i+1), b.refund() + "/" + b.state().label(), amounts[i] + "/CANCELLED");
            if (i == 0) check("U3", reject(h.history()::undo), "A refunded cancellation cannot be undone");
        }
        Hotel h = setup(); Booking b = single(h); cancel(h,b);
        check("R5", b.state().label() + "/" + b.refund(), "CANCELLED/0.00");
    }
    private void lifecycle() {
        List<String> notices = new ArrayList<>(); Hotel h = fresh.apply(notices::add);
        h.clock().date(day("03-10"));
        Booking b = create(h, request(h, 201, "03-10", 3, Membership.REGULAR));
        check("L1", reject(() -> create(h, request(h, 201, "03-12", 2, Membership.REGULAR))), "Room not available for those dates");
        check("L2", create(h, request(h, 201, "03-13", 2, Membership.REGULAR)).state().label(), "PENDING");
        check("L3", reject(() -> create(h, request(h, 302, "03-10", 2, Membership.REGULAR))), "Room under maintenance");
        check("L4", reject(() -> h.history().execute(new CheckInCommand(h.desk(), b))), "Invalid state transition: cannot checkIn while PENDING");
        long createdEmails = notices.stream().filter(s -> s.startsWith("EMAIL") && s.contains("CREATE " + b.id())).count();
        notices.clear(); h.desk().pay(b);
        check("L7", notices.stream().filter(s -> s.startsWith("EMAIL")).count() + "/" +
            notices.stream().filter(s -> s.startsWith("SMS")).count(), "1/0");
        h.history().execute(new CheckInCommand(h.desk(), b)); h.clock().date(day("03-13"));
        h.history().execute(new CheckOutCommand(h.desk(), b));
        long audited = h.audit().entries().stream().filter(s -> s.startsWith("EVENT") && s.contains(b.id())).count();
        check("L5", roomAndTask(h,b) + "/events=" + audited + "/emails=" + (createdEmails + notices.size()),
            "CHECKED_OUT/DIRTY/task=true/events=4/emails=4");
        h.history().undo(); check("U1", roomAndTask(h,b), "CHECKED_IN/OCCUPIED/task=false");
        h.history().redo(); check("U2", roomAndTask(h,b), "CHECKED_OUT/DIRTY/task=true");
        h.housekeeping().clean(201); check("L6", roomAndTask(h,b), "CHECKED_OUT/AVAILABLE/task=false");
        check("L8", reject(() -> new Email("ahmad.mail.com")), "Invalid email");
    }
    public void run() {
        failures = 0; prices(); payments(); refunds(); lifecycle();
        if (failures > 0) throw new HotelException(failures + " scenario(s) failed");
        output.accept("All 24 Appendix A scenarios passed.");
    }
}

