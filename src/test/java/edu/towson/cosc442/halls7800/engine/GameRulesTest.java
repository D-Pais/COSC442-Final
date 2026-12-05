package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameRulesTest {

    @Test
    void documentedGlobalRulesHaveExpectedValues() {
        assertEquals(100, GameRules.NORMAL_ACTION_COST);
        assertEquals(50, GameRules.WATER_EXTRA_COST);
        assertEquals(8, GameRules.DEFAULT_SIGHT_RADIUS);
        assertEquals(200, GameRules.MESSAGE_LOG_CAPACITY);
        assertEquals(0, GameRules.HUB_DEPTH);
        assertEquals(10, GameRules.FINAL_DEPTH);
    }
}
