package hotel.inventory;

import hotel.model.*;
public final class DoubleFactory extends RoomFactory {
    protected Room createRoom(int number, RoomStatus status) { return new DoubleRoom(number, status); }
}

