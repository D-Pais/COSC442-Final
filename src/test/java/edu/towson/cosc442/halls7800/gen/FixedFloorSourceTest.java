package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class FixedFloorSourceTest {

    @Test
    void fixedLayoutsAreCreatedByDepth() {
        FixedFloorSource source = new FixedFloorSource()
                .add("One", "#####", "#@..#", "#####")
                .add("Two", "####", "#.@#", "####");

        Floor first = source.createFloor(0);
        Floor second = source.createFloor(1);
        assertEquals("One", first.name());
        assertEquals("Two", second.name());
        assertEquals(1, source.deepestDepth());
    }

    @Test
    void missingDepthAndTutorialDefaultsAreRejected() {
        FixedFloorSource source = new FixedFloorSource();
        assertEquals(-1, source.deepestDepth());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(0));
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(-1));
    }
}
