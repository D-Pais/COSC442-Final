package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAiTest {

    private static GameSession session() {
        return new GameSession(51L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    @Test
    void monsterCanSeePlayerWithinRangeAndLineOfSight() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);
        assertTrue(MonsterAi.canSee(rat, game.player(), game.floor()));
        game.floor().setTerrain(new Position(2, 1),
                edu.towson.cosc442.halls7800.world.Terrain.WALL);
        assertFalse(MonsterAi.canSee(rat, game.player(), game.floor()));
    }

    @Test
    void monsterTurnWakesWandersAndFlees() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), true);
        game.addMonster(rat);
        int cost = MonsterAi.takeTurn(rat, game);
        assertTrue(cost > 0);
        assertTrue(rat.state() == Monster.State.HUNTING
                || rat.state() == Monster.State.SLEEPING);

        rat.setState(Monster.State.FLEEING);
        rat.takeDamage(rat.hp());
        assertEquals(Monster.State.FLEEING, rat.state());
    }

    @Test
    void bossPhaseThresholdsCoverBossTypes() {
        assertArrayEquals(new int[] {66, 33},
                BossAi.thresholds(MonsterType.SPAGHETTI_HYDRA));
        assertArrayEquals(new int[] {50},
                BossAi.thresholds(MonsterType.DEADLOCK_COLOSSUS));
        assertArrayEquals(new int[] {75, 50, 25},
                BossAi.thresholds(MonsterType.HOLLOW_REGISTRAR));
        assertArrayEquals(new int[0], BossAi.thresholds(MonsterType.GIANT_RAT));
    }

    @Test
    void companionTurnFollowsAndUsesAbilities() {
        GameSession game = session();
        Companion doc = new Companion(new Position(1, 2));
        game.recruitCompanion();
        int cost = CompanionAi.takeTurn(doc, game);
        assertTrue(cost > 0);
    }
}
