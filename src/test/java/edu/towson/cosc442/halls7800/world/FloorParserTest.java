package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FloorParserTest {

    @Test
    void parsesStartStairsAndExit() {
        Floor floor = FloorParser.parse("Test", 2,
                "#####", "#@.>#", "#<..#", "#####");
        assertEquals(new Position(1, 1), floor.entrance());
        assertEquals(new Position(3, 1), floor.exit());
        assertEquals(Terrain.FLOOR, floor.terrainAt(new Position(2, 1)));
    }

    @Test
    void rejectsRaggedUnknownAndEntrancelessLayouts() {
        assertThrows(IllegalArgumentException.class,
                () -> FloorParser.parse("Bad", 0, "##", "#"));
        assertThrows(IllegalArgumentException.class,
                () -> FloorParser.parse("Bad", 0, "###", "#?#"));
        assertThrows(IllegalArgumentException.class,
                () -> FloorParser.parse("Bad", 0, "###", "#.#"));
    }
}
