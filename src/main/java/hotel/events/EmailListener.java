package hotel.events;

import java.util.function.Consumer;
public final class EmailListener implements BookingListener {
    private final Consumer<String> output;
    public EmailListener(Consumer<String> output) { this.output = output; }
    public void onEvent(BookingEvent e) { output.accept("EMAIL " + e.booking().guest().email() + " " + e.description()); }
}

