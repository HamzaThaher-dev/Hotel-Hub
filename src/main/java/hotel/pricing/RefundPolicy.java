package hotel.pricing;

import hotel.model.*;
import java.time.LocalDate;
public interface RefundPolicy { Money refund(Booking booking, LocalDate today); }

