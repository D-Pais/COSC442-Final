package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class LootPlacerTest {

    @Test
    void placeAddsLootToOrdinaryGeneratedRoom() {
        Floor floor = new DungeonGenerator().generate(3, 123L, true);
        FloorContents contents = new FloorContents();
        new LootPlacer().place(floor, contents, new SplitMixRng(7L));
        assertNotNull(contents.piles());
    }
}
