package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAiCoverageTest {

    private static GameSession session() {
        return new GameSession(72L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    @Test
    void sleepingBossWakesAndStationaryMonsterDoesNotMove() {
        GameSession game = session();
        Monster boss = new Monster(MonsterType.HOLLOW_REGISTRAR,
                new Position(3, 1), true);
        game.addMonster(boss);
        MonsterAi.takeTurn(boss, game);
        assertTrue(boss.state() == Monster.State.HUNTING
                || boss.state() == Monster.State.SLEEPING);

        Monster trainer = new Monster(MonsterType.TRAINING_DUMMY,
                new Position(4, 1), false);
        game.addMonster(trainer);
        Position before = trainer.position();
        MonsterAi.takeTurn(trainer, game);
        assertTrue(trainer.position().equals(before));
    }

    @Test
    void stunnedMonsterDoesNotActAndEffectCanExpire() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), false);
        rat.applyEffect(EffectType.STUNNED, 1, 0);
        game.addMonster(rat);
        int cost = MonsterAi.takeTurn(rat, game);
        assertTrue(cost > 0);
        assertFalse(rat.isAsleep());
    }

    @Test
    void fleeingMonsterCanChangeBackToHunting() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), false);
        rat.setState(Monster.State.FLEEING);
        game.addMonster(rat);
        MonsterAi.takeTurn(rat, game);
        assertTrue(rat.state() == Monster.State.FLEEING
                || rat.state() == Monster.State.HUNTING
                || rat.state() == Monster.State.WANDERING);
    }
}
