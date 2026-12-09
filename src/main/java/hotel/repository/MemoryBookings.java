package hotel.repository;

import java.util.*;
import hotel.model.*;
public final class MemoryBookings implements BookingRepository {
    private final Map<String,Booking> items = new LinkedHashMap<>();
    public List<Booking> all() { return List.copyOf(items.values()); }
    public void add(Booking b) {
        if (items.putIfAbsent(b.id(), b) != null) throw new HotelException("Duplicate booking");
    }
    public void remove(Booking b) { items.remove(b.id(), b); }
    public Booking get(String id) {
        Booking b = items.get(id);
        if (b == null) throw new HotelException("Unknown booking " + id);
        return b;
    }
}

