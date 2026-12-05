package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import org.junit.jupiter.api.Test;

class ProceduralFloorSourceTest {

    @Test
    void proceduralSourceCreatesHubGeneratedAndFinalFloors() {
        ProceduralFloorSource source =
                new ProceduralFloorSource(123L, Difficulty.UNDERGRADUATE);
        assertEquals(123L, source.runSeed());
        assertEquals(10, source.deepestDepth());
        assertEquals("The Atrium of 7800", source.createFloor(0).name());
        assertEquals("The Sanctum", source.createFloor(10).name());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(-1));
    }
}
