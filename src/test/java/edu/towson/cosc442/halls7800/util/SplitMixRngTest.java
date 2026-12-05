package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SplitMixRngTest {

    @Test
    void stateRestorationAndBoundsWork() {
        SplitMixRng rng = new SplitMixRng(42L);
        long state = rng.state();
        rng.nextLong();
        rng.setState(state);
        assertEquals(state, rng.state());
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(0));
    }
}
