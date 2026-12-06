package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class BossAiTest {

    @Test
    void bossPhaseThresholdsMatchExpectedTypes() {
        assertArrayEquals(new int[] {66, 33},
                BossAi.thresholds(MonsterType.SPAGHETTI_HYDRA));
        assertArrayEquals(new int[] {50},
                BossAi.thresholds(MonsterType.DEADLOCK_COLOSSUS));
        assertArrayEquals(new int[] {75, 50, 25},
                BossAi.thresholds(MonsterType.HOLLOW_REGISTRAR));
    }

    @Test
    void hydraSummonsAwakeImpsAtBothHealthThresholds() {
        GameSession game = session();
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA,
                new Position(4, 1), false);
        game.addMonster(hydra);

        hydra.takeDamage(15);
        BossAi.checkPhases(hydra, game);
        assertEquals(1, hydra.bossPhase());
        assertEquals(2, game.monsters().size() - 1);
        assertTrue(game.monsters().stream().filter(monster -> monster != hydra)
                .allMatch(monster -> monster.type() == MonsterType.NULL_POINTER_IMP
                        && monster.state() == Monster.State.HUNTING));

        hydra.takeDamage(14);
        BossAi.checkPhases(hydra, game);
        assertEquals(2, hydra.bossPhase());
        assertEquals(4, game.monsters().size() - 1);
    }

    @Test
    void colossusAndWyrmGainTheirPhaseEffectsAtHalfHealth() {
        GameSession game = session();
        Monster colossus = new Monster(MonsterType.DEADLOCK_COLOSSUS,
                new Position(4, 1), false);
        colossus.takeDamage(35);
        BossAi.checkPhases(colossus, game);
        assertEquals(1, colossus.bossPhase());
        assertTrue(colossus.effects().has(EffectType.HASTED));

        Monster wyrm = new Monster(MonsterType.ZERO_DAY_WYRM,
                new Position(5, 1), false);
        wyrm.takeDamage(60);
        BossAi.checkPhases(wyrm, game);
        assertEquals(1, wyrm.bossPhase());
        assertTrue(wyrm.effects().has(EffectType.SHIELDED));
    }

    @Test
    void registrarSummonsTeleportsAndHastesAcrossItsPhases() {
        GameSession game = new GameSession(92L, new FixedFloorSource()
                .add("Long room", "##############", "#@...........#", "#............#", "##############"),
                "Ada");
        game.setRng(RandomStream.AI, new ScriptedRng(new int[100]));
        Monster registrar = new Monster(MonsterType.HOLLOW_REGISTRAR,
                new Position(5, 1), false);
        game.addMonster(registrar);

        registrar.takeDamage(45);
        BossAi.checkPhases(registrar, game);
        assertEquals(1, registrar.bossPhase());
        assertEquals(2, game.monsters().size() - 1);
        Position beforeTeleport = registrar.position();

        registrar.takeDamage(45);
        BossAi.checkPhases(registrar, game);
        assertEquals(2, registrar.bossPhase());
        assertEquals(4, game.monsters().size() - 1);
        assertTrue(registrar.position().distanceTo(beforeTeleport) > 0);

        registrar.takeDamage(45);
        BossAi.checkPhases(registrar, game);
        assertEquals(3, registrar.bossPhase());
        assertTrue(registrar.effects().has(EffectType.HASTED));
    }

    private static GameSession session() {
        return new GameSession(91L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }
}
