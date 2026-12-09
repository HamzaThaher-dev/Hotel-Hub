package hotel.model;

public record Email(String value) {
    public Email {
        if (value == null || !value.matches("[^@\\s]+@[^@\\s.]+(?:[.][^@\\s.]+)+"))
            throw new HotelException("Invalid email");
    }
    @Override public String toString() { return value; }
}

