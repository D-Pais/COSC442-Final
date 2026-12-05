package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class SeedDeriverTest {

    @Test
    void seedsAreDeterministicAndIndependentByStream() {
        long layout = SeedDeriver.derive(42L, 3, RandomStream.LAYOUT);
        assertEquals(layout, SeedDeriver.derive(42L, 3, RandomStream.LAYOUT));
        assertNotEquals(layout, SeedDeriver.derive(42L, 3, RandomStream.COMBAT));
        assertNotEquals(layout, SeedDeriver.derive(42L, 4, RandomStream.LAYOUT));
    }
}
