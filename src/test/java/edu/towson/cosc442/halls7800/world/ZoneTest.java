package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ZoneTest {

    @Test
    void zonesMapDepthAndGeneratedFloors() {
        assertEquals(Zone.ATRIUM, Zone.forDepth(0));
        assertEquals(Zone.UNDERCROFT, Zone.forDepth(3));
        assertEquals(Zone.CLOCKWORK_STACKS, Zone.forDepth(6));
        assertEquals(Zone.SANCTUM, Zone.forDepth(10));
        assertTrue(Zone.UNDERCROFT.isGenerated());
    }
}
