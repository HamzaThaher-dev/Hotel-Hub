package hotel.events;

import java.util.function.Consumer;
public final class SmsListener implements BookingListener {
    private final Consumer<String> output;
    public SmsListener(Consumer<String> output) { this.output = output; }
    public void onEvent(BookingEvent e) {
        e.booking().guest().phone().ifPresent(p -> output.accept("SMS " + p + " " + e.description()));
    }
}

