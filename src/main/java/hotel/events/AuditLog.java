package hotel.events;

import java.util.*;
import java.util.function.Consumer;
public final class AuditLog implements BookingListener, Consumer<String> {
    private final List<String> lines = new ArrayList<>();
    public void accept(String message) { lines.add(message); }
    public void onEvent(BookingEvent e) { accept("EVENT " + e.description()); }
    public List<String> entries() { return List.copyOf(lines); }
}

