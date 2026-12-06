package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.entity.MonsterType;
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

    @Test
    void stateAchievementsUnlockForKillsGoldAndTraps() {
        GameSession session = new GameSession(10L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");
        session.stats().recordKill(MonsterType.GIANT_RAT);
        session.player().addGold(1000);
        for (int i = 0; i < 5; i++) {
            session.stats().recordTrap();
        }

        session.achievements().check(session);

        assertTrue(session.achievements().earned().contains(Achievement.HELLO_WORLD));
        assertTrue(session.achievements().earned().contains(Achievement.TUITION_PAID));
        assertTrue(session.achievements().earned().contains(Achievement.EDGE_CASES));
    }

    @Test
    void cleanCodeAchievementRequiresNoPotionsWhenBossDies() {
        GameSession session = new GameSession(11L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");

        session.achievements().onBossDefeated(session);

        assertEquals(true, session.achievements().earned().contains(Achievement.CLEAN_CODE));
    }
}
