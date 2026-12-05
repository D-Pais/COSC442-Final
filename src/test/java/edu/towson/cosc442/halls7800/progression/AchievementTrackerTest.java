package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class AchievementTrackerTest {
    @Test
    void unlockAndCheckUseSessionState() {
        GameSession session = new GameSession(8L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");
        AchievementTracker tracker = session.achievements();
        assertTrue(tracker.unlock(session, Achievement.HELLO_WORLD));
        assertFalse(tracker.unlock(session, Achievement.HELLO_WORLD));
        assertTrue(tracker.earned().contains(Achievement.HELLO_WORLD));
        tracker.check(session);
    }

    @Test
    void bossDefeatHookDoesNotCrash() {
        GameSession session = new GameSession(9L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");
        assertDoesNotThrow(() -> session.achievements().onBossDefeated(session));
    }
}
