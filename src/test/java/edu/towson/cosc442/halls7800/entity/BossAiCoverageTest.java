package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class BossAiCoverageTest {

    @Test
    void hydraAndColossusPhaseEntrancesWork() {
        GameSession game = new GameSession(73L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA,
                new Position(3, 1), false);
        game.addMonster(hydra);
        hydra.takeDamage(hydra.hp() * 34 / 100);
        BossAi.checkPhases(hydra, game);
        assertTrue(hydra.bossPhase() >= 1);

        Monster colossus = new Monster(MonsterType.DEADLOCK_COLOSSUS,
                new Position(5, 1), false);
        game.addMonster(colossus);
        colossus.takeDamage(colossus.hp() / 2);
        BossAi.checkPhases(colossus, game);
        assertTrue(colossus.effects().has(edu.towson.cosc442.halls7800.effect.EffectType.HASTED));
    }

    @Test
    void registrarAndWyrmThresholdsAdvanceOneOrMorePhases() {
        GameSession game = new GameSession(74L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Monster registrar = new Monster(MonsterType.HOLLOW_REGISTRAR,
                new Position(3, 1), false);
        registrar.takeDamage(registrar.hp() * 80 / 100);
        BossAi.checkPhases(registrar, game);
        assertTrue(registrar.bossPhase() >= 3);

        Monster wyrm = new Monster(MonsterType.ZERO_DAY_WYRM,
                new Position(4, 1), false);
        wyrm.takeDamage(wyrm.hp() / 2);
        BossAi.checkPhases(wyrm, game);
        assertTrue(wyrm.effects().has(edu.towson.cosc442.halls7800.effect.EffectType.SHIELDED));
        assertEquals(1, wyrm.bossPhase());
    }
}
