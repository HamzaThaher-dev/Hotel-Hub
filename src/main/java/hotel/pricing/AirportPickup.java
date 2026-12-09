package hotel.pricing;

import java.math.BigDecimal;
public final class AirportPickup extends Extra {
    public AirportPickup(PriceCalculator inner) { super(inner); }
    protected BigDecimal fee(long nights) { return BigDecimal.valueOf(20); }
}

