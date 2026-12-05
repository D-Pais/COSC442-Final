package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TrapTest {

    @Test
    void trapRevealAndMetadataWork() {
        Trap trap = new Trap(Trap.Type.SPIKE, true);
        assertTrue(trap.isHidden());
        trap.reveal();
        assertFalse(trap.isHidden());
        assertEquals(Trap.Type.SPIKE, trap.type());
        assertTrue(Trap.Type.SPIKE.displayName().contains("spike"));
    }
}
