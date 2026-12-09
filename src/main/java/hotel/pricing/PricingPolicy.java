package hotel.pricing;

import hotel.model.*;
import java.math.BigDecimal;
public interface PricingPolicy {
    BigDecimal adjust(BigDecimal subtotal, DateRange dates, Guest guest);
    default Money quote(BigDecimal subtotal, DateRange dates, Guest guest) {
        return new Money(adjust(subtotal, dates, guest).multiply(new BigDecimal("1.16")));
    }
}

