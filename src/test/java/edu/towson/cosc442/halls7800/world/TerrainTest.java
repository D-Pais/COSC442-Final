package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TerrainTest {

    @Test
    void terrainTraversalAndAppearanceRulesWork() {
        assertTrue(Terrain.FLOOR.isPassable());
        assertFalse(Terrain.WALL.isPassable());
        assertTrue(Terrain.DOOR_CLOSED.isTraversable(true));
        assertFalse(Terrain.DOOR_CLOSED.isTraversable(false));
        assertEquals(Terrain.WALL, Terrain.SECRET_DOOR.appearance());
        assertEquals(Terrain.WALL, Terrain.fromSymbol('#'));
        assertThrows(IllegalArgumentException.class, () -> Terrain.fromSymbol('?'));
    }
}
