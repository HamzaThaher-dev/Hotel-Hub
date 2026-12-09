package hotel.model;

import java.math.BigDecimal;
public final class SingleRoom extends Room {
    public SingleRoom(int number, RoomStatus status) { super(number, status); }
    @Override public BigDecimal charge(long nights) {
        return BigDecimal.valueOf(50).multiply(BigDecimal.valueOf(nights));
    }
}

