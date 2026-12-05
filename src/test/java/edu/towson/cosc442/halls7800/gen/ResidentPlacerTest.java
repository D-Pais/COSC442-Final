package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import org.junit.jupiter.api.Test;

class ResidentPlacerTest {

    @Test
    void atriumResidentsAndBossLookupWork() {
        FloorContents contents = new FloorContents();
        ResidentPlacer.placeAtriumResidents(contents);
        assertEquals(8, contents.npcs().size());
        assertNull(ResidentPlacer.bossFor(1));
    }
}
