package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GamePhaseTest {

    @Test
    void gamePhaseEnumContainsAllStates() {
        assertEquals(3, GamePhase.values().length);
        assertEquals(GamePhase.PLAYING, GamePhase.valueOf("PLAYING"));
        assertEquals(GamePhase.DEAD, GamePhase.valueOf("DEAD"));
        assertEquals(GamePhase.VICTORY, GamePhase.valueOf("VICTORY"));
    }
}
