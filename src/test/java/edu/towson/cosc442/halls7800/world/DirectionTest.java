package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class DirectionTest {

    @Test
    void directionOffsetsAndOppositesAreConsistent() {
        assertEquals(1, Direction.EAST.dx());
        assertEquals(0, Direction.EAST.dy());
        assertEquals(Direction.WEST, Direction.EAST.opposite());
        assertEquals(Direction.SOUTH, Direction.NORTH.opposite());
        assertEquals(Direction.NORTH_EAST, Direction.NORTH.opposite().opposite().clockwise());
    }

    @Test
    void cardinalAndDiagonalListsAreDefined() {
        assertEquals(4, Direction.CARDINALS.size());
        assertEquals(4, Direction.DIAGONALS.size());
        assertFalse(Direction.EAST.isDiagonal());
        assertTrue(Direction.NORTH_EAST.isDiagonal());
    }

    @Test
    void clockwiseAndCounterClockwiseWrapAtEightDirections() {
        assertEquals(Direction.NORTH_EAST, Direction.NORTH.clockwise());
        assertEquals(Direction.NORTH_WEST, Direction.NORTH.counterClockwise());
        assertEquals(Direction.NORTH, Direction.NORTH_WEST.clockwise());
        assertEquals(Direction.NORTH, Direction.NORTH_EAST.counterClockwise());
    }

    @Test
    void fromDeltaAndTowardUseSignOnly() {
        assertEquals(Optional.of(Direction.SOUTH_EAST), Direction.fromDelta(9, 2));
        assertEquals(Optional.of(Direction.NORTH_WEST), Direction.fromDelta(-3, -8));
        assertTrue(Direction.fromDelta(0, 0).isEmpty());
        assertEquals(Optional.of(Direction.NORTH_EAST),
                Direction.toward(new Position(1, 1), new Position(5, -2)));
        assertTrue(Direction.toward(new Position(1, 1), new Position(1, 1)).isEmpty());
    }
}
