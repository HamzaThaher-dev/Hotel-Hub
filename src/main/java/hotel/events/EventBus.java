package hotel.events;

import java.util.List;
public final class EventBus {
    private final List<BookingListener> listeners;
    public EventBus(List<BookingListener> listeners) { this.listeners = List.copyOf(listeners); }
    public void publish(BookingEvent event) { listeners.forEach(l -> l.onEvent(event)); }
}

