package hotel.ui;

import java.time.*;
import java.util.Objects;
public final class HotelClock extends Clock {
    private final Clock source;
    private LocalDate override;
    public HotelClock(Clock source) { this.source = source; }
    public void date(LocalDate date) { override = Objects.requireNonNull(date); }
    public ZoneId getZone() { return source.getZone(); }
    public Clock withZone(ZoneId zone) {
        return override == null ? source.withZone(zone) : Clock.fixed(instant(), zone);
    }
    public Instant instant() {
        return override == null ? source.instant() : override.atStartOfDay(getZone()).toInstant();
    }
}

