package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WorldEnumsTest {

    @Test
    void terrainSymbolsAndTraversalRulesAreConsistent() {
        assertEquals('#', Terrain.WALL.symbol());
        assertTrue(Terrain.WALL.isSolid());
        assertFalse(Terrain.WALL.isPassable());
        assertTrue(Terrain.DOOR_CLOSED.isDoor());
        assertTrue(Terrain.DOOR_OPEN.isPassable());
        assertTrue(Terrain.DOOR_CLOSED.isTraversable(true));
        assertFalse(Terrain.DOOR_CLOSED.isTraversable(false));
        assertEquals(Terrain.FLOOR, Terrain.fromSymbol('.'));
        assertThrows(IllegalArgumentException.class, () -> Terrain.fromSymbol('?'));
    }

    @Test
    void trapAndZonePropertiesAreAvailable() {
        Trap trap = new Trap(Trap.Type.SPIKE, true);
        assertEquals(Trap.Type.SPIKE, trap.type());
        assertTrue(trap.isHidden());
        assertEquals("spike trap", Trap.Type.SPIKE.displayName());

        assertEquals(Zone.ATRIUM, Zone.forDepth(0));
        assertEquals(Zone.UNDERCROFT, Zone.forDepth(3));
        assertEquals(Zone.CLOCKWORK_STACKS, Zone.forDepth(6));
        assertTrue(Zone.UNDERCROFT.isGenerated());
        assertEquals("The Atrium of 7800", Zone.ATRIUM.floorName(0));
    }

    @Test
    void roomTypesAndRoomRolesCoverDisplayNames() {
        assertEquals(RoomType.PLAIN, RoomType.valueOf("PLAIN"));
        assertEquals(Room.Role.ORDINARY, Room.Role.valueOf("ORDINARY"));
        assertEquals(10, Zone.SANCTUM.firstDepth());
    }
}
