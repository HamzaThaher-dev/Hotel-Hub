package hotel.ui;
import hotel.model.*;
import hotel.command.*;
import hotel.payment.*;
import java.time.*;
import java.nio.file.*;
import java.util.*;
public class EdgeChecks {
    static void expect(boolean ok,String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS " + name); }
    static String rejected(Runnable r) { try { r.run(); return "allowed"; } catch (HotelException e) { return e.getMessage(); } }
    static Booking make(Hotel h, int room, String first, int nights) {
        var guest = new Guest("Mira",new Email("mira@example.org"), Optional.of("12345"),Membership.REGULAR);
        LocalDate d = LocalDate.parse(first);
        var b = h.desk().prepare(new Booking.Builder().guest(guest).room(h.desk().room(room)).dates(d,d.plusDays(nights)));
        h.history().execute(new CreateBookingCommand(h.desk(),b)); return b;
    }
    public static void main(String[] args) throws Exception {
        List<String> notices = new ArrayList<>();
        Hotel h = Main.open(Path.of("rooms.txt"),notices::add);
        Booking b = make(h,101,"2026-03-31",2);
        expect(notices.stream().anyMatch(s -> s.startsWith("SMS")),"phone enables SMS");
        h.desk().pay(b);
        h.clock().date(LocalDate.parse("2026-03-30"));
        expect(rejected(()->h.desk().checkIn(b)).contains("on 2026-03-31"),"wrong date");
        expect(rejected(()->h.desk().noShow(b)).contains("Too early"),"early no-show");
        h.clock().date(b.dates().start());
        h.history().execute(new CheckInCommand(h.desk(),b));
        h.history().execute(new CheckOutCommand(h.desk(),b));
        h.history().undo();h.history().undo(); h.history().redo();h.history().redo();
        expect(b.state().label().equals("CHECKED_OUT") && h.housekeeping().awaitingCleaning(b),"multi-level undo and redo");
        expect(h.reports().monthly(YearMonth.of(2026,3)).contains("1/248 | occupancy 0.40% | revenue USD 116.00"),"cross-month March report");
        expect(h.reports().monthly(YearMonth.of(2026,4)).contains("1/240 | occupancy 0.42% | revenue USD 0.00"),"cross-month April report");
        Booking next = make(h,101,"2026-04-02",1);h.desk().pay(next);h.clock().date(next.dates().start());
        expect(rejected(()->h.desk().checkIn(next)).contains("DIRTY"),"dirty check-in refused");
        h.housekeeping().clean(101);h.desk().noShow(next);
        expect(next.state().label().equals("NO_SHOW") && next.refund().equals(Money.ZERO),"no-show with zero refund");
        expect(rejected(()->h.desk().pay(next)).contains("Invalid state"),"terminal state");
        h.desk().provider(h.providers().get("GLOBALPAY"));Booking later=make(h,102,"2026-05-01",1);h.desk().pay(later);
        PaymentGateway original=later.receipt().provider();
        h.desk().provider(h.providers().get("PAYFAST"));h.clock().date(LocalDate.parse("2026-04-24"));h.desk().cancel(later);
        expect(original==h.providers().get("GLOBALPAY") && later.refund().equals(later.total()),"refund to original gateway at seven-day boundary");
        Booking shortNotice=make(h,103,"2026-05-01",1);h.desk().pay(shortNotice);
        h.clock().date(LocalDate.parse("2026-04-29"));h.desk().cancel(shortNotice);
        expect(shortNotice.refund().toString().equals("29.00"),"two-day boundary");
        Booking large=make(h,301,"2026-11-01",40);
        expect(rejected(()->h.desk().pay(large)).contains("over transaction limit") && large.receipt()==null,"PayFast decline remains unpaid");
    }
}
