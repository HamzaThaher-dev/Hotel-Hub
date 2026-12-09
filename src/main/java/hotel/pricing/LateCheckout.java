package hotel.pricing;

import java.math.BigDecimal;
public final class LateCheckout extends Extra {
    public LateCheckout(PriceCalculator inner) { super(inner); }
    protected BigDecimal fee(long nights) { return BigDecimal.valueOf(25); }
}

