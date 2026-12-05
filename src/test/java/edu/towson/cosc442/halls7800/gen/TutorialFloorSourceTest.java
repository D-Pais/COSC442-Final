package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class TutorialFloorSourceTest {

    @Test
    void tutorialSourceCreatesOnlyFloorZero() {
        TutorialFloorSource source = new TutorialFloorSource();
        Floor floor = source.createFloor(0);
        assertEquals("Orientation Hall", floor.name());
        assertEquals(0, source.deepestDepth());
        assertTrue(source.isTutorial());
        assertTrue(source.populate(floor).npcs().size() > 0);
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(1));
    }
}
