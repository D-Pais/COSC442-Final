package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EquippableItemTest {

    @Test
    void equippableUpgradeCurseAndRevealStateWork() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -2, false);
        assertTrue(weapon.isCursed());
        assertFalse(weapon.isKnown());
        weapon.reveal();
        weapon.removeCurse();
        assertFalse(weapon.isCursed());
        assertTrue(weapon.isKnown());
        weapon.addUpgrade(3);
        assertTrue(weapon.upgrade() >= 3);
    }
}
