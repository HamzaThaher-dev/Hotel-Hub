package hotel.model;

import java.math.*;
public record Money(BigDecimal amount) {
    public static final Money ZERO = new Money(BigDecimal.ZERO);
    public Money { amount = amount.setScale(2, RoundingMode.HALF_UP); }
    public Money times(String factor) { return new Money(amount.multiply(new BigDecimal(factor))); }
    @Override public String toString() { return amount.toPlainString(); }
}

