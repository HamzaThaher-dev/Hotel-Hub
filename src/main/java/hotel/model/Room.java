package hotel.model;

import java.math.BigDecimal;
public abstract class Room {
    private final int number;
    private RoomStatus status;
    protected Room(int number, RoomStatus status) {
        if (number <= 0 || status == null) throw new HotelException("Invalid room");
        this.number = number;
        this.status = status;
    }
    public int number() { return number; }
    public RoomStatus status() { return status; }
    public abstract BigDecimal charge(long nights);
    public void ensureBookable() {
        if (status == RoomStatus.MAINTENANCE) throw new HotelException("Room under maintenance");
    }
    public void change(RoomStatus expected, RoomStatus next) {
        if (status != expected) throw new HotelException("Room " + number + " is " + status + ", expected " + expected);
        status = next;
    }
}

