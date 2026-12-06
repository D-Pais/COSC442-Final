package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {

    @Test
    void tutorialAlwaysScoresZero() {
        FixedFloorSource source = new TutorialFloorSourceAdapter();
        GameSession session = new GameSession(1L, source, "Tutor");
        assertEquals(0, ScoreCalculator.score(session));
    }

    @Test
    void difficultyChangesARegularScore() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####");
        GameSession freshman = new GameSession(1L, source, "A", Difficulty.FRESHMAN);
        GameSession graduate = new GameSession(1L, source, "A", Difficulty.GRADUATE);

        assertEquals(ScoreCalculator.score(freshman) * 4,
                ScoreCalculator.score(graduate) * 1);
    }

    @Test
    void scoreIncludesStatsAndDifficulty() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####");
        GameSession freshman = new GameSession(2L, source, "A", Difficulty.FRESHMAN);
        freshman.player().addExperience(10);
        freshman.stats().addGoldCollected(100);
        freshman.stats().recordBoss();

        assertEquals(310,
                ScoreCalculator.score(freshman));
    }

    private static final class TutorialFloorSourceAdapter extends FixedFloorSource {
        private TutorialFloorSourceAdapter() {
            add("Tutorial", "#####", "#@..#", "#####");
        }
        @Override public boolean isTutorial() {
            return true;
        }
    }
}
