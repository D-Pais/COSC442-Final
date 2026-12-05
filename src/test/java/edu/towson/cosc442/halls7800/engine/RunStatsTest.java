package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import org.junit.jupiter.api.Test;

class RunStatsTest {

    @Test
    void aggregateStatsIgnoreNegativeAmounts() {
        RunStats stats = new RunStats();
        stats.recordKill(MonsterType.OFF_BY_ONE_GOBLIN);
        stats.recordKill(MonsterType.OFF_BY_ONE_GOBLIN);
        stats.recordBoss();
        stats.recordPotion();
        stats.recordPotion();
        stats.recordScroll();
        stats.recordTrap();
        stats.addDamageDealt(12);
        stats.addDamageDealt(-5);
        stats.addDamageTaken(7);
        stats.addDamageTaken(-2);
        stats.addGoldCollected(100);
        stats.addGoldCollected(-20);
        stats.setCauseOfDeath("flames");

        assertEquals(2, stats.totalKills());
        assertEquals(2, stats.killsByType().get(MonsterType.OFF_BY_ONE_GOBLIN));
        assertEquals(12, stats.damageDealt());
        assertEquals(7, stats.damageTaken());
        assertEquals(2, stats.potionsDrunk());
        assertEquals(1, stats.scrollsRead());
        assertEquals(100, stats.goldCollected());
        assertEquals(1, stats.trapsTriggered());
        assertEquals(1, stats.bossesDefeated());
        assertEquals("flames", stats.causeOfDeath());
        assertThrows(UnsupportedOperationException.class,
                () -> stats.killsByType().clear());
    }
}
