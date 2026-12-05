package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAbilitiesTest {

    @Test
    void missAndDeadMonsterAbilitiesDoNothing() {
        GameSession game = new GameSession(92L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                new Position(3, 1), false);
        MonsterAbilities.afterHit(game, ooze, AttackResult.miss());
        assertEquals(0, ooze.generation());
    }
}
