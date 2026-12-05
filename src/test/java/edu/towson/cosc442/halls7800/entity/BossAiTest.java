package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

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
}
