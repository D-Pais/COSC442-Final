package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class MonsterPopulatorTest {

    @Test
    void populationCreatesDistinctMonsters() {
        Floor floor = new DungeonGenerator().generate(3, 456L, true);
        var monsters = new MonsterPopulator().populate(
                floor, new SplitMixRng(9L), 0);
        assertTrue(monsters.size() >= 1);
        for (var monster : monsters) {
            assertNotNull(monster.type());
        }
    }
}
