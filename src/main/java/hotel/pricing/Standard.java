package hotel.pricing;

import hotel.model.*;
import java.math.BigDecimal;
public final class Standard implements PricingPolicy {
    public BigDecimal adjust(BigDecimal subtotal, DateRange dates, Guest guest) {
        int month = dates.start().getMonthValue();
        if (month == 7 || month == 8) subtotal = subtotal.multiply(new BigDecimal("1.20"));
        if (dates.nights() >= 7) subtotal = subtotal.multiply(new BigDecimal("0.90"));
        return subtotal.multiply(new BigDecimal(guest.membership().factor()));
    }
}

