package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import org.junit.jupiter.api.Test;

class MonsterTypeTest {
    @Test
    void everyMonsterTypeHasValidMetadata() {
        for (MonsterType type : MonsterType.values()) {
            assertTrue(type.displayName().length() > 0);
            assertTrue(type.description().length() > 0);
            assertTrue(type.maxHp() > 0);
            assertTrue(type.experience() >= 0);
            AttackProfile melee = type.meleeProfile();
            assertTrue(melee.maxDamage() >= melee.minDamage());
        }
    }

    @Test
    void traitsDepthAndGlyphRulesWork() {
        MonsterType goblin = MonsterType.OFF_BY_ONE_GOBLIN;
        assertFalse(goblin.has(MonsterTrait.BOSS));
        assertTrue(goblin.appearsAt(1));
        assertFalse(goblin.appearsAt(99));
        assertEquals('g', goblin.glyph());
        assertTrue(MonsterType.HOLLOW_REGISTRAR.has(MonsterTrait.BOSS));
    }

    @Test
    void rangedProfilesAreValidOrAbsent() {
        for (MonsterType type : MonsterType.values()) {
            AttackProfile ranged = type.rangedProfile();
            if (ranged != null) {
                assertTrue(ranged.maxDamage() >= ranged.minDamage());
            }
        }
    }
}
