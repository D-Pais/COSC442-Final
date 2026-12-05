package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomPlacerTest {

    @Test
    void placesNonOverlappingRooms() {
        Floor floor = new Floor(30, 20, 3, "Test");
        List<Room> rooms = new RoomPlacer().place(
                floor, Zone.UNDERCROFT, new SplitMixRng(123L));
        assertTrue(rooms.size() >= 1);
        for (int i = 0; i < rooms.size(); i++) {
            for (int j = i + 1; j < rooms.size(); j++) {
                assertTrue(!rooms.get(i).intersects(rooms.get(j),
                        RoomPlacer.ROOM_MARGIN));
            }
        }
    }
}
