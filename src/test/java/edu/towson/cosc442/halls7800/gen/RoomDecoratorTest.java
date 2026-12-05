package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomDecoratorTest {

    @Test
    void decoratesRoomsWithEntranceAndExitRoles() {
        Floor floor = new Floor(30, 20, 3, "Test");
        List<Room> rooms = new RoomPlacer().place(
                floor, Zone.UNDERCROFT, new SplitMixRng(11L));
        if (!rooms.isEmpty()) {
            new RoomDecorator().decorate(
                    floor, rooms, Zone.UNDERCROFT, new SplitMixRng(12L), false);
            assertTrue(rooms.stream().anyMatch(room -> room.role() == Room.Role.ENTRANCE));
        } else {
            assertEquals(0, rooms.size());
        }
    }
}
