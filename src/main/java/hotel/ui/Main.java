package hotel.ui;

import hotel.model.*;
import hotel.events.*;
import hotel.repository.*;
import hotel.command.*;
import hotel.payment.*;
import hotel.pricing.*;
import hotel.inventory.*;
import hotel.service.*;
import com.thirdparty.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.function.*;
import java.io.*;
public final class Main {
    static Hotel open(Path file, Consumer<String> output) throws IOException {
        Map<Integer,Room> rooms = new RoomLoader(Map.of("SINGLE", new SingleFactory(), "DOUBLE", new DoubleFactory(),
            "SUITE", new SuiteFactory())).load(file);
        Map<String,PaymentGateway> gateways = Map.of("PAYFAST", new PayFastAdapter(new PayFastClient(), "demo"),
            "GLOBALPAY", new GlobalPayAdapter(new GlobalPayGateway(), "demo"));
        Map<String,PricingPolicy> policies = Map.of("STANDARD", new Standard(), "RAMADAN", new RamadanOffer());
        String configured = System.getProperty("hotel.provider", "PAYFAST").toUpperCase(Locale.ROOT);
        if (!gateways.containsKey(configured)) throw new HotelException("Unknown configured provider: " + configured);
        var clock = new HotelClock(Clock.systemDefaultZone());
        var audit = new AuditLog(); var housekeeping = new Housekeeping(); var bookings = new MemoryBookings();
        var bus = new EventBus(List.of(new EmailListener(output), new SmsListener(output), housekeeping, audit));
        var ordinary = new NoticeRefund();
        var desk = new Desk(bookings, rooms, Map.of(Membership.REGULAR, ordinary, Membership.SILVER, ordinary,
            Membership.GOLD, new GoldRefund()), bus, housekeeping, clock, policies.get("STANDARD"), gateways.get(configured));
        return new Hotel(desk, bookings, new CommandHistory(audit), housekeeping, audit,
            new Reports(bookings, rooms.size(), output), clock, gateways, policies, rooms);
    }
    public static void main(String[] args) throws IOException {
        Path rooms = Path.of(System.getProperty("hotel.rooms", "rooms.txt"));
        Function<Consumer<String>,Hotel> fresh = output -> {
            try { return open(rooms, output); } catch (IOException e) { throw new UncheckedIOException(e); }
        };
        var scenarios = new Scenarios(fresh, System.out::println);
        if (List.of(args).contains("--acceptance")) { scenarios.run(); return; }
        var console = new ConsoleMenu(fresh.apply(System.out::println), new Scanner(System.in), scenarios);
        console.run();
    }
}

