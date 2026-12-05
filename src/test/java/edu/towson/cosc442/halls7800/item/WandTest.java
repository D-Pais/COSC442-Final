package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class WandTest {

    @Test
    void wandChargesRechargeAndNameWork() {
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        assertEquals(3, wand.charges());
        assertEquals(3, wand.capacity());
        assertTrue(wand.useCharge());
        assertEquals(2, wand.charges());
        assertTrue(wand.name(new Identification(new SplitMixRng(1L))).contains("2/3"));
        assertTrue(wand.tickRecharge() == false);
    }

    @Test
    void exhaustedWandCannotUseCharge() {
        Wand wand = new Wand(Wand.Kind.INTERRUPTS, 1);
        assertTrue(wand.useCharge());
        assertFalse(wand.useCharge());
    }
}
