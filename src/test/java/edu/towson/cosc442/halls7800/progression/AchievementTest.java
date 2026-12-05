package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AchievementTest {

    @Test
    void everyAchievementHasTitleAndDescription() {
        for (Achievement achievement : Achievement.values()) {
            assertTrue(achievement.title().length() > 0);
            assertTrue(achievement.description().length() > 0);
        }
    }
}
