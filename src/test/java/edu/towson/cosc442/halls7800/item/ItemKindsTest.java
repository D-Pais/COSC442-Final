package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemKindsTest {
    @Test
    void armorKindsExposeValidMetadata() {
        for (Armor.Kind kind : Armor.Kind.values()) {
            assertTrue(kind.displayName().length() > 0);
            assertTrue(kind.spawnWeight() >= 0);
            assertTrue(kind.armor() >= 0);
            assertTrue(kind.evasionPenalty() >= 0);
        }
    }

    @Test
    void weaponKindsExposeValidProfiles() {
        for (Weapon.Kind kind : Weapon.Kind.values()) {
            assertTrue(kind.displayName().length() > 0);
            assertTrue(kind.maxDamage() >= kind.minDamage());
            assertTrue(kind.attackCost() > 0);
            assertTrue(kind.spawnWeight() >= 0);
        }
    }

    @Test
    void foodPotionScrollAndThrownKindsHaveValidMetadata() {
        for (Food.Kind kind : Food.Kind.values()) {
            assertTrue(kind.satiety() >= 0);
            assertTrue(kind.spawnWeight() >= 0);
        }
        for (Potion.Kind kind : Potion.Kind.values()) {
            assertTrue(kind.displayName().length() > 0);
            assertTrue(kind.spawnWeight() >= 0);
        }
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            assertTrue(kind.displayName().length() > 0);
            assertTrue(kind.spawnWeight() >= 0);
        }
        for (ThrownWeapon.Kind kind : ThrownWeapon.Kind.values()) {
            assertTrue(kind.spawnWeight() >= 0);
        }
    }

    @Test
    void thrownWeaponProfileAndCategoryMetadataWork() {
        for (ItemCategory category : ItemCategory.values()) {
            assertTrue(category.glyph() != '\0');
            assertTrue(category.color().startsWith("#"));
        }
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 3);
        assertTrue(darts.isStackable());
        assertTrue(darts.profile(10).maxDamage() >= darts.profile(10).minDamage());
        assertFalse(darts.canStackWith(new Potion(Potion.Kind.HEALING, 1)));
    }
}
