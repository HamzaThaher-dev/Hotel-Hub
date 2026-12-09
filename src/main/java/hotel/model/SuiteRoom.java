package hotel.model;

import java.math.BigDecimal;
public final class SuiteRoom extends Room {
    public SuiteRoom(int number, RoomStatus status) { super(number, status); }
    @Override public BigDecimal charge(long nights) {
        return BigDecimal.valueOf(180).multiply(BigDecimal.valueOf(nights)).add(BigDecimal.valueOf(25));
    }
}

