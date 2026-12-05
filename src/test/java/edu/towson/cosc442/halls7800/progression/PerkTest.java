package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PerkTest {

    @Test
    void everyPerkHasTitleAndDescription() {
        for (Perk perk : Perk.values()) {
            assertTrue(perk.title().length() > 0);
            assertTrue(perk.description().length() > 0);
        }
    }
}
