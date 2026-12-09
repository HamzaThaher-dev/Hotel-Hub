package hotel.pricing;

import hotel.model.*;
import java.math.BigDecimal;
public final class RamadanOffer implements PricingPolicy {
    public BigDecimal adjust(BigDecimal subtotal, DateRange dates, Guest guest) {
        return subtotal.multiply(new BigDecimal("0.85"));
    }
}

