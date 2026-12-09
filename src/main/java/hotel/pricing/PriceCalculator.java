package hotel.pricing;

import java.math.BigDecimal;
import hotel.model.Room;
public interface PriceCalculator { BigDecimal subtotal(Room room, long nights); }

