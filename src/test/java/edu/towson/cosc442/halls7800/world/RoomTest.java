package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RoomTest {

    @Test
    void boundsInteriorAndWallsAreCalculated() {
        Room room = new Room(2, 3, 4, 3, 2);
        assertEquals(5, room.right());
        assertEquals(5, room.bottom());
        assertEquals(6, room.area());
        assertTrue(room.contains(new Position(4, 5)));
        assertFalse(room.contains(new Position(2, 4)));
        assertTrue(room.isOnWall(new Position(2, 4)));
        assertEquals(6, room.interior().size());
        assertEquals(10, room.wallPositions().size());
    }

    @Test
    void rolesDoorwaysConnectionsAndDeadEndsWork() {
        Room room = new Room(1, 2, 2, 2, 2);
        room.setRole(Room.Role.VAULT);
        room.setType(RoomType.PILLARED);
        room.addDoorway(new Position(2, 1));
        room.addDoorway(new Position(2, 1));
        room.setOpenings(1);
        room.connectTo(7);

        assertEquals(Room.Role.VAULT, room.role());
        assertEquals(RoomType.PILLARED, room.type());
        assertEquals(1, room.doorways().size());
        assertTrue(room.isDeadEnd());
        assertTrue(room.connections().contains(7));
        assertTrue(room.toString().contains("Room#1"));
    }

    @Test
    void outwardAndIntersectionsValidateRoomGeometry() {
        Room room = new Room(0, 3, 3, 2, 2);
        assertEquals(Direction.NORTH, room.outwardFrom(new Position(4, 2)));
        assertEquals(Direction.SOUTH, room.outwardFrom(new Position(4, 5)));
        assertEquals(Direction.WEST, room.outwardFrom(new Position(2, 4)));
        assertEquals(Direction.EAST, room.outwardFrom(new Position(5, 4)));
        assertThrows(IllegalArgumentException.class, () -> room.outwardFrom(new Position(0, 0)));
        assertFalse(room.intersects(new Room(1, 8, 8, 1, 1), 0));
        assertThrows(IllegalArgumentException.class, () -> new Room(0, 0, 0, 0, 1));
    }
}
