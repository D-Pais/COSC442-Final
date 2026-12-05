package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EffectTypeTest {

    @Test
    void everyEffectHasAdjectiveAndDisplayText() {
        for (EffectType type : EffectType.values()) {
            assertTrue(type.displayName().length() > 0);
            assertTrue(type.adjective().length() > 0);
            assertTrue(type.endPhrase().length() > 0);
        }
    }
}
