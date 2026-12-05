package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class FloorTest {

    @Test
    void terrainBoundsVisibilityAndCountingWork() {
        Floor floor = new Floor(7, 6, 2, "Test");
        floor.fillRect(1, 1, 5, 4, Terrain.FLOOR);
        floor.setTerrain(new Position(3, 2), Terrain.DOOR_CLOSED);

        assertEquals(Terrain.WALL, floor.terrainAt(new Position(-1, 0)));
        assertTrue(floor.isInBounds(new Position(6, 5)));
        assertFalse(floor.isInBounds(new Position(7, 5)));
        assertTrue(floor.isInterior(new Position(3, 3)));
        assertTrue(floor.isPassable(new Position(2, 2)));
        assertFalse(floor.isPassable(new Position(0, 0)));
        assertEquals(20, floor.openTileCount());
        assertEquals(1, floor.count(Terrain.DOOR_CLOSED));

        floor.updateVisibility(List.of(new Position(2, 2), new Position(3, 3)));
        assertTrue(floor.isVisible(new Position(2, 2)));
        assertTrue(floor.isExplored(new Position(3, 3)));
        floor.revealAll();
        assertTrue(floor.isExplored(new Position(5, 4)));
    }

    @Test
    void doorsMovementRoomsAndEntrancesWork() {
        Floor floor = new Floor(7, 7, 1, "Room");
        floor.fillRect(1, 1, 5, 5, Terrain.FLOOR);
        floor.setTerrain(new Position(3, 3), Terrain.DOOR_CLOSED);
        floor.setEntrance(new Position(2, 2));
        floor.setExit(new Position(4, 4));
        Room room = new Room(0, 1, 1, 5, 5);
        floor.addRoom(room);

        assertTrue(floor.canStep(new Position(2, 3), Direction.EAST, true));
        assertFalse(floor.canStep(new Position(2, 3), Direction.EAST, false));
        assertEquals(new Position(2, 2), floor.entrance());
        assertEquals(new Position(4, 4), floor.exit());
        assertEquals(room, floor.roomAt(new Position(3, 3)));
        assertEquals(Zone.forDepth(1), floor.zone());
        assertEquals(24, floor.passablePositions().size());
    }

    @Test
    void invalidFloorAndDoorSettingsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Floor(2, 2, 0, "Bad"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(3, 3, -1, "Bad"));
        Floor floor = new Floor(5, 5, 0, "Valid");
        assertThrows(IndexOutOfBoundsException.class,
                () -> floor.setTerrain(new Position(5, 5), Terrain.FLOOR));
    }
}
