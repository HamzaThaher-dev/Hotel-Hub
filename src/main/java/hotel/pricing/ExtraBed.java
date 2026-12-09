package hotel.pricing;

import java.math.BigDecimal;
public final class ExtraBed extends Extra {
    public ExtraBed(PriceCalculator inner) { super(inner); }
    protected BigDecimal fee(long nights) { return BigDecimal.valueOf(15).multiply(BigDecimal.valueOf(nights)); }
}

