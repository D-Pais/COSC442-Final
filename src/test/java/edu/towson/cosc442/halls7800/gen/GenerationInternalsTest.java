package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.List;
import org.junit.jupiter.api.Test;

class GenerationInternalsTest {

    @Test
    void monsterPopulationAndTrapLootPlacersRunOnGeneratedFloors() {
        Floor floor = new DungeonGenerator().generate(3, 12345L, true);
        SplitMixRng rng = new SplitMixRng(77L);
        FloorContents contents = new FloorContents();

        MonsterPopulator populator = new MonsterPopulator();
        for (var monster : populator.populate(floor, rng, 0)) {
            contents.addMonster(monster);
        }
        new LootPlacer().place(floor, contents, rng);
        new TrapPlacer().place(floor, contents, rng);

        assertFalse(floor.rooms().isEmpty());
    }

    @Test
    void monsterTableGroupCountAndResidentBossRulesWork() {
        assertEquals(6, MonsterPopulator.groupCount(3));
        assertTrue(MonsterPopulator.tableFor(3).totalWeight() > 0);
        assertEquals(MonsterType.SPAGHETTI_HYDRA, ResidentPlacer.bossFor(3));
        assertEquals(MonsterType.DEADLOCK_COLOSSUS, ResidentPlacer.bossFor(6));
        assertEquals(MonsterType.ZERO_DAY_WYRM, ResidentPlacer.bossFor(9));
        assertEquals(null, ResidentPlacer.bossFor(1));

        assertTrue(TrapPlacer.trapCount(3) >= 1);
        assertTrue(TrapPlacer.tableFor(3).totalWeight() > 0);
    }

    @Test
    void atriumResidentsAndCorridorSpanningTreeAreValid() {
        FloorContents contents = new FloorContents();
        ResidentPlacer.placeAtriumResidents(contents);
        assertEquals(8, contents.npcs().size());

        List<Room> rooms = List.of(
                new Room(0, 2, 2, 2, 2),
                new Room(1, 8, 2, 2, 2),
                new Room(2, 8, 8, 2, 2));
        List<int[]> edges = CorridorCarver.spanningTree(rooms);
        assertEquals(2, edges.size());
        assertNotNull(Zone.UNDERCROFT.roomTypes());
    }
}
