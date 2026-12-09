package hotel.service;

import hotel.model.*;
import hotel.repository.BookingRepository;
import java.math.*;
import java.nio.file.*;
import java.io.IOException;
import java.time.*;
import java.util.function.Consumer;
public final class Reports {
    private final BookingRepository bookings;
    private final int roomCount;
    private final Consumer<String> output;
    public Reports(BookingRepository bookings, int roomCount, Consumer<String> output) {
        this.bookings = bookings; this.roomCount = roomCount; this.output = output;
    }
    public String monthly(YearMonth month) {
        DateRange period = new DateRange(month.atDay(1), month.plusMonths(1).atDay(1));
        long nights = 0; BigDecimal revenue = BigDecimal.ZERO;
        for (Booking b : bookings.all()) {
            if (b.state().reservesDates()) nights += b.dates().sharedNights(period);
            if (YearMonth.from(b.dates().start()).equals(month)) {
                if (b.state().earnsRevenue()) revenue = revenue.add(b.total().amount());
                revenue = revenue.subtract(b.refund().amount());
            }
        }
        long capacity = (long)roomCount * month.lengthOfMonth();
        BigDecimal percent = capacity == 0 ? BigDecimal.ZERO :
            BigDecimal.valueOf(nights * 100).divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP);
        return month + " | booked room-nights " + nights + "/" + capacity + " | occupancy " + percent +
            "% | revenue USD " + new Money(revenue);
    }
    public void export(YearMonth month, Path path) throws IOException {
        String report = monthly(month); Files.writeString(path, report + System.lineSeparator()); output.accept(report);
    }
}

