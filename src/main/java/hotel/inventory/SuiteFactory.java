package hotel.inventory;

import hotel.model.*;
public final class SuiteFactory extends RoomFactory {
    protected Room createRoom(int number, RoomStatus status) { return new SuiteRoom(number, status); }
}

