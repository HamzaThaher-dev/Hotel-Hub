package hotel.model;

import java.time.*;
import java.time.temporal.ChronoUnit;
public record DateRange(LocalDate start, LocalDate end) {
    public DateRange {
        if (start == null || end == null || !end.isAfter(start))
            throw new HotelException("Check-out must be after check-in");
    }
    public long nights() { return ChronoUnit.DAYS.between(start, end); }
    public boolean overlaps(DateRange other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
    public long sharedNights(DateRange other) {
        LocalDate first = start.isAfter(other.start) ? start : other.start;
        LocalDate last = end.isBefore(other.end) ? end : other.end;
        return Math.max(0, ChronoUnit.DAYS.between(first, last));
    }
}

