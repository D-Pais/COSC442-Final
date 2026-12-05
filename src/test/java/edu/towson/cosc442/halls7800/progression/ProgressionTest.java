package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import org.junit.jupiter.api.Test;

class ProgressionTest {

    @Test
    void experienceThresholdsAndLevelRulesAreChecked() {
        assertEquals(0, Experience.thresholdFor(1));
        assertEquals(8, Experience.thresholdFor(2));
        assertEquals(976, Experience.thresholdFor(15));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(0));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(16));
        assertEquals(1, Experience.levelFor(-1));
        assertEquals(2, Experience.levelFor(8));
        assertEquals(15, Experience.levelFor(Integer.MAX_VALUE));
        assertTrue(Experience.grantsPerk(3));
        assertFalse(Experience.grantsPerk(2));
        assertTrue(Experience.grantsEvasion(4));
        assertFalse(Experience.grantsEvasion(3));
    }

    @Test
    void difficultyDescriptionsAndTransitionsCoverEdges() {
        assertEquals(50, Difficulty.FRESHMAN.scorePercent());
        assertEquals(200, Difficulty.GRADUATE.scorePercent());
        assertEquals(Difficulty.FRESHMAN, Difficulty.FRESHMAN.easier());
        assertEquals(Difficulty.UNDERGRADUATE, Difficulty.GRADUATE.easier());
        assertEquals(Difficulty.GRADUATE, Difficulty.GRADUATE.harder());
        assertEquals(Difficulty.UNDERGRADUATE, Difficulty.FRESHMAN.harder());
    }

    @Test
    void enumDisplayTextIsAvailable() {
        assertEquals("Toughness", Perk.TOUGHNESS.title());
        assertTrue(Perk.SHARPSHOOTER.description().contains("Thrown"));
        assertEquals("Commencement", Achievement.COMMENCEMENT.title());
        assertTrue(Achievement.FULL_COVERAGE.description().contains("Identify"));
    }
}
