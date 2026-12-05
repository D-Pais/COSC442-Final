package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import org.junit.jupiter.api.Test;

class WeaponTest {

    @Test
    void weaponProfileUsesKindAndUpgrade() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 2, true);
        assertEquals(Weapon.Kind.DAGGER, weapon.kind());
        assertTrue(weapon.accuracyBonus() >= Weapon.Kind.DAGGER.accuracyBonus());
        AttackProfile profile = weapon.profile(10);
        assertTrue(profile.maxDamage() >= profile.minDamage());
        assertTrue(weapon.value() > 0);
    }
}
