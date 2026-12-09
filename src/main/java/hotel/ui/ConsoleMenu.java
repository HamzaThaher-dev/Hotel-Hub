package hotel.ui;

import hotel.command.*;
import hotel.model.*;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.io.IOException;
public final class ConsoleMenu {
    private final Hotel h;
    private final Scanner in;
    private final Scenarios scenarios;
    public ConsoleMenu(Hotel h, Scanner in, Scenarios scenarios) { this.h = h; this.in = in; this.scenarios = scenarios; }
    private String ask(String prompt) { System.out.print(prompt + "> "); return in.nextLine().trim(); }
    private int number(String prompt) { return Integer.parseInt(ask(prompt)); }
    private LocalDate date(String prompt) { return LocalDate.parse(ask(prompt + " YYYY-MM-DD")); }
    private Booking booking() { return h.bookings().get(ask("Booking ID")); }
    private void list() {
        h.rooms().values().stream().sorted(Comparator.comparingInt(Room::number)).forEach(r ->
            System.out.println(r.number() + " " + r.getClass().getSimpleName() + " " + r.status()));
        for (Booking b : h.bookings().all()) System.out.println(b.id() + " " + b.guest().name() + " room " +
            b.room().number() + " " + b.dates() + " " + b.state().label() + " USD " + b.total() + " requests " + b.requests());
    }
    private void create() {
        Guest guest = new Guest(ask("Guest name"), new Email(ask("Email")), Optional.of(ask("Phone or Enter")),
            Membership.valueOf(ask("REGULAR / SILVER / GOLD").toUpperCase(Locale.ROOT)));
        var builder = new Booking.Builder().guest(guest).room(h.desk().room(number("Room number")))
            .dates(date("Check-in"), date("Check-out"));
        if (ask("Extra bed? y/n").equalsIgnoreCase("y")) builder.extraBed();
        if (ask("Airport pickup? y/n").equalsIgnoreCase("y")) builder.airportPickup();
        if (ask("Late checkout? y/n").equalsIgnoreCase("y")) builder.lateCheckout();
        Booking b = h.desk().prepare(builder.requests(ask("Special requests or Enter")));
        h.history().execute(new CreateBookingCommand(h.desk(), b));
        System.out.println(b.id() + " total USD " + b.total());
    }
    private void reception() {
        switch (ask("1 List | 2 Create | 3 Pay | 4 Check in | 5 Check out | 6 Cancel | 7 No-show | 8 Undo | 9 Redo")) {
            case "1" -> list();
            case "2" -> create();
            case "3" -> h.desk().pay(booking());
            case "4" -> h.history().execute(new CheckInCommand(h.desk(), booking()));
            case "5" -> h.history().execute(new CheckOutCommand(h.desk(), booking()));
            case "6" -> {
                Booking b = booking(); h.history().execute(new CancelBookingCommand(h.desk(), b));
                System.out.println("Refund USD " + b.refund());
            }
            case "7" -> h.desk().noShow(booking());
            case "8" -> h.history().undo();
            case "9" -> h.history().redo();
            default -> throw new HotelException("Unknown action");
        }
    }
    private void manager() throws IOException {
        switch (ask("1 Pricing | 2 Provider | 3 Monthly report | 4 Audit | 5 Set demonstration date")) {
            case "1" -> h.desk().pricing(select(h.policies()));
            case "2" -> h.desk().provider(select(h.providers()));
            case "3" -> h.reports().export(YearMonth.parse(ask("Month YYYY-MM")),Path.of(ask("Output filename")));
            case "4" -> h.audit().entries().forEach(System.out::println);
            case "5" -> h.clock().date(date("Hotel date"));
            default -> throw new HotelException("Unknown action");
        }
    }
    private <T> T select(Map<String,T> values) {
        T selected = values.get(ask(values.keySet().toString()).toUpperCase(Locale.ROOT));
        if (selected == null) throw new HotelException("Unknown choice");
        return selected;
    }
    public void run() {
        while (true) {
            try {
                switch (ask("Hotel date " + h.desk().today() + " | 1 Receptionist | 2 Housekeeping | 3 Manager | 4 Run acceptance scenarios | 0 Exit")) {
                    case "0" -> { return; }
                    case "1" -> reception();
                    case "2" -> {
                        System.out.println("Cleaning tasks " + h.housekeeping().tasks());
                        String room = ask("Room to clean or Enter to return");
                        if (!room.isEmpty()) h.housekeeping().clean(Integer.parseInt(room));
                    }
                    case "3" -> manager();
                    case "4" -> scenarios.run();
                    default -> throw new HotelException("Unknown role");
                }
            } catch (NoSuchElementException e) { return; }
              catch (HotelException | IllegalArgumentException | DateTimeException | IOException e) { System.out.println("Error: " + e.getMessage()); }
        }
    }
}

