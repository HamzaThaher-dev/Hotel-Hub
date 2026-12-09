package hotel.model;

import java.math.BigDecimal;
public final class DoubleRoom extends Room {
    public DoubleRoom(int number, RoomStatus status) { super(number, status); }
    @Override public BigDecimal charge(long nights) {
        return BigDecimal.valueOf(90).multiply(BigDecimal.valueOf(nights));
    }
}

