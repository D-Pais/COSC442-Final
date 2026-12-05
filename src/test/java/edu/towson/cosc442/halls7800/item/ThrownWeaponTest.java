package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ThrownWeaponTest {

    @Test
    void thrownWeaponStackAndProfileWork() {
        ThrownWeapon weapon = new ThrownWeapon(ThrownWeapon.Kind.DART, 5);
        assertEquals(5, weapon.quantity());
        assertTrue(weapon.isStackable());
        AttackProfile profile = weapon.profile(8);
        assertTrue(profile.maxDamage() >= profile.minDamage());
        assertTrue(weapon.name(new Identification(new SplitMixRng(1L))).length() > 0);
    }
}
