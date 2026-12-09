package hotel.events;

import hotel.model.*;
import java.util.*;
public final class Housekeeping implements BookingListener {
    private final Map<Integer,Booking> tasks = new TreeMap<>();
    public void onEvent(BookingEvent event) {
        Booking b = event.booking();
        if ("CHECK_OUT".equals(event.action())) tasks.put(b.room().number(), b);
        if ("UNDO_CHECK_OUT".equals(event.action())) tasks.remove(b.room().number(), b);
    }
    public Set<Integer> tasks() { return Set.copyOf(tasks.keySet()); }
    public boolean awaitingCleaning(Booking b) { return tasks.get(b.room().number()) == b; }
    public void clean(int roomNumber) {
        Booking task = tasks.get(roomNumber);
        if (task == null) throw new HotelException("No open cleaning task for room " + roomNumber);
        task.room().change(RoomStatus.DIRTY, RoomStatus.AVAILABLE);
        tasks.remove(roomNumber);
    }
}

