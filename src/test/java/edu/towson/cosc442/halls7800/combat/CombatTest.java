package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatTest {
    private static GameSession session() {
        return new GameSession(5L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");
    }

    @Test
    void rangedAttackRequiresAProfile() {
        GameSession game = session();
        Player player = game.player();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);
        assertThrows(IllegalArgumentException.class, () -> Combat.attack(game, player, goblin, true));
    }

    @Test
    void missLeavesMonsterAlive() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(99, 50, 1));
        Player player = game.player();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);
        AttackResult result = Combat.attack(game, player, goblin, false);
        assertTrue(!result.hit());
        assertTrue(goblin.isAlive());
    }

    @Test
    void hitAlertsSleepingMonster() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(1, 1, 1, 0));
        Player player = game.player();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), true);
        AttackResult result = Combat.attack(game, player, goblin, false);
        assertTrue(result.hit());
        assertTrue(goblin.state() == Monster.State.HUNTING);
    }

    @Test
    void poisonDoesNotApplyWhenShieldAbsorbsTheWholeHit() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0, 0, 0, 0));
        Player player = game.player();
        player.applyEffect(EffectType.SHIELDED, 10, 4);
        Monster goblin = new Monster(MonsterType.SYNTAX_ERROR_SPRITE,
                new Position(2, 1), false);
        AttackProfile poisonBite = AttackProfile.basic(
                100, 1, 1, 0, "bite");
        AttackProfile withPoison = new AttackProfile(
                100, 1, 1, poisonBite.damageType(), 0,
                EffectType.POISONED, 100, 5, 2, "bite");

        AttackResult result = Combat.attackWith(
                game, goblin, player, withPoison, false);

        assertEquals(1, result.absorbed());
        assertEquals(0, result.damage());
        assertTrue(result.inflicted() == null);
        assertFalse(player.effects().has(EffectType.POISONED));
    }

    @Test
    void killingMonsterRemovesItAndRecordsStats() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0, 0, 0));
        Player player = game.player();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN,
                new Position(2, 1), false);
        goblin.takeDamage(goblin.hp() - 1);
        game.addMonster(goblin);

        AttackResult result = Combat.attack(game, player, goblin, false);

        assertTrue(result.hit());
        assertTrue(result.killed());
        assertFalse(goblin.isAlive());
        assertEquals(1, game.stats().totalKills());
    }
}
