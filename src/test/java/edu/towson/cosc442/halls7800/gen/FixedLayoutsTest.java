package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FixedLayoutsTest {

    @Test
    void fixedLayoutsExposeAtriumSanctumAndTutorialMaps() {
        assertNotNull(FixedLayouts.ATRIUM);
        assertNotNull(FixedLayouts.SANCTUM);
        assertNotNull(FixedLayouts.ORIENTATION);
        assertTrue(FixedLayouts.ATRIUM.length > 0);
        assertTrue(FixedLayouts.SANCTUM.length > 0);
        assertTrue(FixedLayouts.ORIENTATION.length > 0);
    }
}
