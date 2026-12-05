package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DamageTypeTest {

    @Test
    void onlyPhysicalDamageIsReducedByArmor() {
        assertTrue(DamageType.PHYSICAL.reducedByArmor());
        assertFalse(DamageType.FIRE.reducedByArmor());
        assertFalse(DamageType.POISON.reducedByArmor());
        assertFalse(DamageType.ARCANE.reducedByArmor());
    }
}
