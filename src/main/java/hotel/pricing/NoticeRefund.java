package hotel.pricing;

import hotel.model.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public final class NoticeRefund implements RefundPolicy {
    public Money refund(Booking booking, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, booking.dates().start());
        if (days >= 7) return booking.total();
        if (days >= 2) return booking.total().times("0.50");
        return Money.ZERO;
    }
}

