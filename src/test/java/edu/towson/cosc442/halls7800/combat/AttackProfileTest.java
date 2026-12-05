package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.effect.EffectType;
import org.junit.jupiter.api.Test;

class AttackProfileTest {

    @Test
    void basicAndAccuracyCopyWork() {
        AttackProfile profile = AttackProfile.basic(70, 2, 5, 10, "hit");
        assertEquals(DamageType.PHYSICAL, profile.damageType());
        assertEquals(72, profile.withAccuracyBonus(2).accuracy());
        assertEquals("hit", profile.verb());
    }

    @Test
    void invalidDamageRangesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AttackProfile(50, -1, 2, DamageType.FIRE, 5,
                        EffectType.BURNING, 100, 3, 2, "burn"));
        assertThrows(IllegalArgumentException.class,
                () -> new AttackProfile(50, 5, 4, DamageType.FIRE, 5,
                        null, 0, 0, 0, "burn"));
    }
}
