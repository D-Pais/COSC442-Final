package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapPlacerTest {

    @Test
    void trapCountAndPlacementWork() {
        Floor floor = new DungeonGenerator().generate(4, 321L, true);
        FloorContents contents = new FloorContents();
        new TrapPlacer().place(floor, contents, new SplitMixRng(8L));
        assertEquals(1, TrapPlacer.trapCount(0));
        assertEquals(3, TrapPlacer.trapCount(4));
        assertEquals(5, TrapPlacer.trapCount(9));
        assertTrue(contents.traps().size() >= 3);
        assertTrue(contents.traps().size() <= 4);
        contents.traps().forEach((position, trap) -> {
            assertTrue(trap.isHidden());
            assertEquals(Terrain.FLOOR, floor.terrainAt(position));
            assertTrue(position.distanceTo(floor.entrance()) > TrapPlacer.SAFE_RADIUS);
            Room room = floor.roomAt(position);
            assertTrue(room == null || room.role() != Room.Role.ENTRANCE);
        });
    }

    @Test
    void trapdoorsSpawnAboveButNotOnBossFloors() {
        for (int bossDepth : new int[] {3, 6, 9}) {
            assertTrue(TrapPlacer.tableFor(bossDepth - 1).weightOf(Trap.Type.TRAPDOOR) > 0);
            assertEquals(0, TrapPlacer.tableFor(bossDepth).weightOf(Trap.Type.TRAPDOOR));
        }
        assertEquals(0, TrapPlacer.tableFor(9).weightOf(Trap.Type.TRAPDOOR));
        assertEquals(0, TrapPlacer.tableFor(1).weightOf(Trap.Type.POISON_NEEDLE));
        assertTrue(TrapPlacer.tableFor(2).weightOf(Trap.Type.POISON_NEEDLE) > 0);
        assertEquals(0, TrapPlacer.tableFor(3).weightOf(Trap.Type.FLAME_VENT));
        assertTrue(TrapPlacer.tableFor(4).weightOf(Trap.Type.FLAME_VENT) > 0);
        assertEquals(0, TrapPlacer.tableFor(2).weightOf(Trap.Type.TELEPORTER));
        assertTrue(TrapPlacer.tableFor(3).weightOf(Trap.Type.TELEPORTER) > 0);
    }
}
