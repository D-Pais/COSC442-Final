package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StatusEffectTest {

    @Test
    void statusEffectValidatesAndRenders() {
        StatusEffect effect = new StatusEffect(EffectType.POISONED, 3, 2);
        assertEquals(EffectType.POISONED, effect.type());
        assertEquals(3, effect.remaining());
        assertEquals(2, effect.magnitude());
        assertTrue(effect.toString().contains("Poison"));
        assertThrows(IllegalArgumentException.class,
                () -> new StatusEffect(EffectType.POISONED, 0, 1));
    }
}
