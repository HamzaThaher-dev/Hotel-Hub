package hotel.ui;

import hotel.model.*;
import hotel.pricing.*;
import hotel.payment.*;
import hotel.events.*;
import hotel.service.*;
import hotel.command.*;
import hotel.repository.*;
import java.util.*;
public record Hotel(Desk desk, BookingRepository bookings, CommandHistory history, Housekeeping housekeeping,
                    AuditLog audit, Reports reports, HotelClock clock, Map<String,PaymentGateway> providers,
                    Map<String,PricingPolicy> policies, Map<Integer,Room> rooms) {
    public Hotel { providers = Map.copyOf(providers); policies = Map.copyOf(policies); rooms = Map.copyOf(rooms); }
}

