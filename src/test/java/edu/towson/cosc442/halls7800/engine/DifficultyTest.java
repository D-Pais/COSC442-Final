package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DifficultyTest {

    @Test
    void difficultyScoreAndTransitionsWork() {
        assertEquals(50, Difficulty.FRESHMAN.scorePercent());
        assertEquals(100, Difficulty.UNDERGRADUATE.scorePercent());
        assertEquals(200, Difficulty.GRADUATE.scorePercent());
        assertEquals(Difficulty.UNDERGRADUATE, Difficulty.GRADUATE.easier());
        assertEquals(Difficulty.GRADUATE, Difficulty.UNDERGRADUATE.harder());
    }
}
