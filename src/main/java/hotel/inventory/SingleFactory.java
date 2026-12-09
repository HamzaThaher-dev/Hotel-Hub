package hotel.inventory;

import hotel.model.*;
public final class SingleFactory extends RoomFactory {
    protected Room createRoom(int number, RoomStatus status) { return new SingleRoom(number, status); }
}

