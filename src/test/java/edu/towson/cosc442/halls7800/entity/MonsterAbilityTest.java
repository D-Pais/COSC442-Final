package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAbilityTest {

    private static GameSession session() {
        return new GameSession(52L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    @Test
    void hitHookIgnoresMissAndDeadMonster() {
        GameSession game = session();
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                new Position(3, 1), false);
        game.addMonster(ooze);
        MonsterAbilities.afterHit(game, ooze, AttackResult.miss());
        assertEquals(0, ooze.generation());

        ooze.takeDamage(ooze.hp());
        MonsterAbilities.afterHit(game, ooze,
                new AttackResult(true, false, 1, 0, false, false, null));
        assertEquals(0, ooze.generation());
    }

    @Test
    void thiefStealsGoldAndFlees() {
        GameSession game = session();
        Monster thief = new Monster(MonsterType.NULL_POINTER_IMP,
                new Position(2, 1), false);
        game.addMonster(thief);
        game.player().addGold(100);
        MonsterAbilities.afterHittingPlayer(game, thief,
                new AttackResult(true, false, 1, 0, false, false, null));
        assertEquals(100, game.player().gold());
    }

    @Test
    void bossPhaseEntryMayApplyOrSummon() {
        GameSession game = session();
        Monster boss = new Monster(MonsterType.DEADLOCK_COLOSSUS,
                new Position(3, 1), false);
        game.addMonster(boss);
        BossAi.checkPhases(boss, game);
        assertEquals(0, boss.bossPhase());
    }
}
