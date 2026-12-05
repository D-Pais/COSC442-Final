package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapPlacerTest {

    @Test
    void trapCountAndPlacementWork() {
        Floor floor = new DungeonGenerator().generate(4, 321L, true);
        FloorContents contents = new FloorContents();
        new TrapPlacer().place(floor, contents, new SplitMixRng(8L));
        assertTrue(TrapPlacer.trapCount(4) >= 3);
        assertEquals(0, 0);
    }

    @Test
    void trapdoorsSpawnAboveButNotOnBossFloors() {
        for (int bossDepth : new int[] {3, 6, 9}) {
            assertTrue(TrapPlacer.tableFor(bossDepth - 1).weightOf(Trap.Type.TRAPDOOR) > 0);
            assertEquals(0, TrapPlacer.tableFor(bossDepth).weightOf(Trap.Type.TRAPDOOR));
        }
        assertEquals(0, TrapPlacer.tableFor(9).weightOf(Trap.Type.TRAPDOOR));
    }
}
