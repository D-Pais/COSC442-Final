package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import org.junit.jupiter.api.Test;

class GameFactoryTest {

    @Test
    void factoryCreatesRegularAndTutorialSessions() {
        GameSession regular = GameFactory.newGame(42L, "Ada", Difficulty.GRADUATE);
        assertEquals("Ada", regular.player().name());
        assertEquals(Difficulty.GRADUATE, regular.difficulty());
        assertFalse(regular.isTutorial());

        GameSession tutorial = GameFactory.newTutorial("Ada");
        assertTrue(tutorial.isTutorial());
    }
}
