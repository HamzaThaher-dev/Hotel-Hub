package hotel.inventory;

import hotel.model.*;
import java.util.*;
import java.io.IOException;
import java.nio.file.*;
public final class RoomLoader {
    private final Map<String, RoomFactory> factories;
    public RoomLoader(Map<String, RoomFactory> factories) { this.factories = Map.copyOf(factories); }
    public Map<Integer,Room> load(Path file) throws IOException {
        Map<Integer,Room> rooms = new TreeMap<>();
        int line = 0;
        for (String raw : Files.readAllLines(file)) {
            line++;
            String row = raw.trim();
            if (row.isEmpty() || row.startsWith("#")) continue;
            String[] fields = row.split(";", -1);
            try {
                if (fields.length < 2 || fields.length > 3) throw new IllegalArgumentException();
                RoomFactory factory = factories.get(fields[0].trim());
                if (factory == null) throw new IllegalArgumentException();
                int number = Integer.parseInt(fields[1].trim());
                RoomStatus status = fields.length == 3 ? RoomStatus.valueOf(fields[2].trim()) : RoomStatus.AVAILABLE;
                if (rooms.putIfAbsent(number, factory.make(number, status)) != null) throw new IllegalArgumentException();
            } catch (IllegalArgumentException e) { throw new HotelException("Invalid or duplicate room at line " + line + ": " + row); }
        }
        return Collections.unmodifiableMap(rooms);
    }
}

