package hotel.pricing;

import java.math.BigDecimal;
import hotel.model.Room;
public final class RoomCharge implements PriceCalculator {
    public BigDecimal subtotal(Room room, long nights) { return room.charge(nights); }
}

