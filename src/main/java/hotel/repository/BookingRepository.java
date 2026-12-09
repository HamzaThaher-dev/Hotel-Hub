package hotel.repository;

import java.util.List;
import hotel.model.Booking;
public interface BookingRepository {
    List<Booking> all();
    void add(Booking booking);
    void remove(Booking booking);
    Booking get(String id);
}

