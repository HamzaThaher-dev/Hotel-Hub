package hotel.pricing;

import hotel.model.*;
import java.time.LocalDate;
public final class GoldRefund implements RefundPolicy {
    public Money refund(Booking booking, LocalDate today) { return booking.total(); }
}

