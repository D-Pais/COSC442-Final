package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExperienceTest {

    @Test
    void experienceCurvesAndLevelRewardsWork() {
        assertEquals(0, Experience.thresholdFor(1));
        assertEquals(8, Experience.thresholdFor(2));
        assertEquals(976, Experience.thresholdFor(15));
        assertEquals(15, Experience.levelFor(Integer.MAX_VALUE));
        assertTrue(Experience.grantsPerk(3));
        assertFalse(Experience.grantsPerk(2));
        assertTrue(Experience.grantsEvasion(4));
    }
}
