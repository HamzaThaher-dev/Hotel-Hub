package hotel.pricing;

import java.math.BigDecimal;
import hotel.model.Room;
public abstract class Extra implements PriceCalculator {
    private final PriceCalculator inner;
    protected Extra(PriceCalculator inner) { this.inner = inner; }
    protected abstract BigDecimal fee(long nights);
    public BigDecimal subtotal(Room room, long nights) { return inner.subtotal(room, nights).add(fee(nights)); }
}

