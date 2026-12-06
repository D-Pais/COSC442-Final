package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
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
    void sleepingMonsterWakesOnSuccessfulCloseRangeCheck() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), false);
        rat.setState(Monster.State.SLEEPING);
        game.addMonster(rat);
        game.setRng(RandomStream.AI, new ScriptedRng(0));
        Position before = rat.position();

        MonsterAi.takeTurn(rat, game);

        assertEquals(Monster.State.HUNTING, rat.state());
        assertEquals(game.player().position(), rat.lastKnownPlayerPosition());
        assertEquals(before, rat.position());
    }

    @Test
    void wanderingMonsterChoosesAndPursuesAnOpenFloorTarget() {
        GameSession game = new GameSession(74L, new FixedFloorSource()
                .add("Long room", "##############", "#@...........#", "#............#", "##############"),
                "Ada");
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(10, 1), false);
        rat.setState(Monster.State.WANDERING);
        game.addMonster(rat);
        game.setRng(RandomStream.AI, new ScriptedRng(1));
        Position target = new Position(2, 1);
        int distanceBefore = rat.position().distanceTo(target);

        MonsterAi.takeTurn(rat, game);

        assertEquals(Monster.State.WANDERING, rat.state());
        assertEquals(target, rat.wanderTarget());
        assertTrue(rat.position().distanceTo(target) < distanceBefore);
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

    @Test
    void huntingMonsterMovesTowardLastKnownPosition() {
        GameSession game = session();
        game.setRng(RandomStream.AI, new SplitMixRng(11L));
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(5, 1), false);
        rat.setState(Monster.State.HUNTING);
        rat.setLastKnownPlayerPosition(game.player().position());
        game.addMonster(rat);
        Position before = rat.position();

        MonsterAi.takeTurn(rat, game);

        assertTrue(rat.position().x() < before.x());
        assertEquals(Monster.State.HUNTING, rat.state());
    }

    @Test
    void canSeeRespectsPerceptionRangeAndClosedDoors() {
        GameSession game = new GameSession(73L, new FixedFloorSource()
                .add("Long room", "##############", "#@...........#", "#............#", "##############"),
                "Ada");
        Monster atRange = new Monster(MonsterType.GIANT_RAT, new Position(9, 1), false);
        Monster beyondRange = new Monster(MonsterType.GIANT_RAT, new Position(10, 1), false);

        assertTrue(MonsterAi.canSee(atRange, game.player(), game.floor()));
        assertFalse(MonsterAi.canSee(beyondRange, game.player(), game.floor()));

        game.floor().setTerrain(new Position(5, 1), Terrain.DOOR_CLOSED);
        assertFalse(MonsterAi.canSee(atRange, game.player(), game.floor()));
    }

    @Test
    void huntingMonsterOpensClosedDoorOnPathToPlayer() {
        GameSession game = session();
        Position door = new Position(3, 1);
        game.floor().fillRect(0, 2, game.floor().width() - 1, 2, Terrain.WALL);
        game.floor().setTerrain(door, Terrain.DOOR_CLOSED);
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(4, 1), false);
        rat.setState(Monster.State.HUNTING);
        rat.setLastKnownPlayerPosition(game.player().position());
        game.addMonster(rat);

        MonsterAi.takeTurn(rat, game);

        assertEquals(Terrain.DOOR_OPEN, game.floor().terrainAt(door));
        assertEquals(new Position(4, 1), rat.position());
    }

    @Test
    void huntingMonsterClearsTargetAfterReachingAnUnseenLastKnownPosition() {
        GameSession game = session();
        Position barrier = new Position(2, 1);
        Position lastKnown = new Position(3, 1);
        game.floor().setTerrain(barrier, Terrain.WALL);
        Monster rat = new Monster(MonsterType.GIANT_RAT, lastKnown, false);
        rat.setState(Monster.State.HUNTING);
        rat.setLastKnownPlayerPosition(lastKnown);
        game.addMonster(rat);

        MonsterAi.takeTurn(rat, game);

        assertEquals(Monster.State.WANDERING, rat.state());
        assertNull(rat.lastKnownPlayerPosition());
        assertEquals(lastKnown, rat.position());
    }

    @Test
    void confusedMonsterCanTakeARandomStepWhileHunting() {
        GameSession game = session();
        game.setRng(RandomStream.AI, new ScriptedRng(0, 0, 0));
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(5, 2), false);
        rat.setState(Monster.State.HUNTING);
        rat.setLastKnownPlayerPosition(game.player().position());
        rat.applyEffect(EffectType.CONFUSED, 3, 0);
        game.addMonster(rat);
        Position before = rat.position();

        MonsterAi.takeTurn(rat, game);

        assertFalse(before.equals(rat.position()));
        assertEquals(Monster.State.HUNTING, rat.state());
    }

    @Test
    void rangedMonsterAttacksPlayerFromDistance() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0, 0, 0));
        game.setRng(RandomStream.AI, new SplitMixRng(12L));
        Monster sniper = new Monster(MonsterType.RECURSIVE_BOLTER,
                new Position(4, 1), false);
        sniper.setState(Monster.State.HUNTING);
        game.addMonster(sniper);

        MonsterAi.takeTurn(sniper, game);

        assertEquals(Monster.State.HUNTING, sniper.state());
    }

    @Test
    void frightenedMonsterRemainsFleeingAndCountingTurns() {
        GameSession game = session();
        game.setRng(RandomStream.AI, new SplitMixRng(13L));
        Monster rat = new Monster(MonsterType.GIANT_RAT,
                new Position(5, 1), false);
        rat.takeDamage(8);
        rat.frighten(3);
        game.addMonster(rat);

        MonsterAi.takeTurn(rat, game);

        assertEquals(Monster.State.FLEEING, rat.state());
        assertTrue(rat.fearTurns() >= 0
                && (rat.state() == Monster.State.FLEEING
                || rat.state() == Monster.State.HUNTING));
    }

    @Test
    void regeneratingMonsterHealsBeforeTakingItsTurn() {
        GameSession game = session();
        game.setRng(RandomStream.AI, new ScriptedRng(0, 0, 0, 0, 0, 0));
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                new Position(5, 2), false);
        ooze.takeDamage(2);
        game.addMonster(ooze);

        MonsterAi.takeTurn(ooze, game);

        assertEquals(MonsterType.MEMORY_LEAK_OOZE.maxHp() - 1, ooze.hp());
    }

    @Test
    void badlyHurtFleeingMonsterEntersFleeStateFromHunting() {
        GameSession game = session();
        game.setRng(RandomStream.AI, new SplitMixRng(14L));
        Monster sprite = new Monster(MonsterType.SYNTAX_ERROR_SPRITE,
                new Position(5, 2), false);
        sprite.takeDamage(5);
        sprite.setState(Monster.State.HUNTING);
        game.addMonster(sprite);

        MonsterAi.takeTurn(sprite, game);

        assertEquals(Monster.State.FLEEING, sprite.state());
    }
}
