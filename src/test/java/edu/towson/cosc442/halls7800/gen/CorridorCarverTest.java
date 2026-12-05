package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.List;
import org.junit.jupiter.api.Test;

class CorridorCarverTest {

    @Test
    void spanningTreeConnectsEveryRoom() {
        List<Room> rooms = List.of(
                new Room(0, 2, 2, 2, 2),
                new Room(1, 8, 2, 2, 2),
                new Room(2, 8, 8, 2, 2));
        List<int[]> edges = CorridorCarver.spanningTree(rooms);
        assertEquals(2, edges.size());
    }

    @Test
    void connectReturnsAtLeastOneSpanningEdge() {
        Floor floor = new Floor(20, 20, 1, "Test");
        List<Room> rooms = List.of(
                new Room(0, 2, 2, 2, 2),
                new Room(1, 8, 8, 2, 2));
        for (Room room : rooms) {
            for (edu.towson.cosc442.halls7800.world.Position p : room.interior()) {
                floor.setTerrain(p, edu.towson.cosc442.halls7800.world.Terrain.FLOOR);
            }
        }
        List<int[]> edges = new CorridorCarver().connect(
                floor, rooms, Zone.UNDERCROFT, new SplitMixRng(3L));
        assertTrue(edges.size() >= 1);
    }
}
