package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RandomStreamTest {

    @Test
    void randomStreamsIncludeCoreGamePurposes() {
        assertTrue(RandomStream.LAYOUT.name().length() > 0);
        assertTrue(RandomStream.COMBAT.name().length() > 0);
        assertTrue(RandomStream.EFFECTS.name().length() > 0);
    }
}
