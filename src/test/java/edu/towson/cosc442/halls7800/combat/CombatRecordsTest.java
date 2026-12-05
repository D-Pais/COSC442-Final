package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import org.junit.jupiter.api.Test;

class CombatRecordsTest {

    @Test
    void basicProfileAndAccuracyCopyPreserveValues() {
        AttackProfile basic = AttackProfile.basic(70, 2, 5, 10, "hit");
        assertEquals(DamageType.PHYSICAL, basic.damageType());
        assertEquals(72, basic.withAccuracyBonus(2).accuracy());
        assertEquals("hit", basic.verb());
    }

    @Test
    void profileRejectsInvalidDamageRanges() {
        assertThrows(IllegalArgumentException.class,
                () -> new AttackProfile(50, -1, 2, DamageType.FIRE, 5, null, 0, 0, 0, "burn"));
        assertThrows(IllegalArgumentException.class,
                () -> new AttackProfile(50, 5, 4, DamageType.FIRE, 5, null, 0, 0, 0, "burn"));
    }

    @Test
    void missAndDamageTypesCoverResultStates() {
        AttackResult miss = AttackResult.miss();
        assertFalse(miss.hit());
        assertFalse(miss.critical());
        assertFalse(miss.killed());
        assertEquals(0, miss.damage());

        AttackResult poisoned = new AttackResult(true, true, 8, 2, false, true, EffectType.POISONED);
        assertTrue(poisoned.hit());
        assertTrue(poisoned.critical());
        assertTrue(poisoned.killed());
        assertEquals(EffectType.POISONED, poisoned.inflicted());

        assertTrue(DamageType.PHYSICAL.reducedByArmor());
        assertFalse(DamageType.FIRE.reducedByArmor());
        assertFalse(DamageType.POISON.reducedByArmor());
        assertFalse(DamageType.ARCANE.reducedByArmor());
    }
}
