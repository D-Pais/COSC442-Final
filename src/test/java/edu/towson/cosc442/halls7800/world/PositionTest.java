package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void stepEastIncreasesColumn() {
        assertEquals(new Position(4, 2), new Position(3, 2).step(Direction.EAST));
    }

    @Test
    void stepNorthDecreasesRow() {
        assertEquals(new Position(3, 1), new Position(3, 2).step(Direction.NORTH));
    }

    @Test
    void offsetAndDistancesWork() {
        Position origin = new Position(2, 3);
        assertEquals(new Position(5, 1), origin.offset(3, -2));
        assertEquals(3, origin.distanceTo(new Position(5, 1)));
        assertEquals(5, origin.manhattanDistanceTo(new Position(5, 1)));
        assertEquals(13, origin.squaredDistanceTo(new Position(5, 1)));
    }

    @Test
    void adjacencyAndNeighborListsWork() {
        Position center = new Position(4, 4);
        assertTrue(center.isAdjacentTo(new Position(5, 4)));
        assertTrue(center.isAdjacentTo(new Position(5, 5)));
        assertFalse(center.isAdjacentTo(center));
        assertFalse(center.isAdjacentTo(new Position(6, 4)));
        assertEquals(8, center.neighbors().size());
        assertEquals(4, center.orthogonalNeighbors().size());
        assertEquals("(4,4)", center.toString());
    }
}
