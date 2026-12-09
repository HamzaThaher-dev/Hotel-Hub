package hotel.model;

import java.util.Optional;
public record Guest(String name, Email email, Optional<String> phone, Membership membership) {
    public Guest {
        if (name == null || name.isBlank() || email == null || membership == null)
            throw new HotelException("Guest needs a name, email and membership");
        phone = phone == null ? Optional.empty() : phone.map(String::trim).filter(p -> !p.isEmpty());
    }
}

