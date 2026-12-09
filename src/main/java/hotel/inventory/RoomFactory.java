package hotel.inventory;

import hotel.model.*;
public abstract class RoomFactory {
    public Room make(int number, RoomStatus status) { return createRoom(number, status); }
    protected abstract Room createRoom(int number, RoomStatus status);
}

