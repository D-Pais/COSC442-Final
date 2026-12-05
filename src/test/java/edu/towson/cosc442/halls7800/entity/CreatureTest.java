package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CreatureTest {

    private static final class TestCreature extends Creature {
        TestCreature(Position position, int hp) {
            super("test creature", position, hp);
        }
        @Override public AttackProfile meleeAttack() {
            return AttackProfile.basic(5, 1, 2, 5, "hit");
        }
        @Override protected int act(GameSession session) {
            return 100;
        }
    }

    @Test
    void hitPointsHealingAndPositionWork() {
        TestCreature creature = new TestCreature(new Position(2, 3), 10);
        assertEquals(4, creature.takeDamage(4));
        assertEquals(6, creature.hp());
        assertEquals(4, creature.heal(4));
        assertEquals(10, creature.hp());
        assertEquals(0, creature.takeDamage(-1));
        creature.setPosition(new Position(5, 5));
        assertEquals(new Position(5, 5), creature.position());
        creature.setMaxHp(5);
        assertEquals(5, creature.hp());
        assertEquals(5, creature.maxHp());
    }

    @Test
    void combatRatingsEffectsAndGrammarWork() {
        TestCreature creature = new TestCreature(new Position(1, 1), 10);
        assertEquals("The test creature", creature.subject());
        assertEquals("the test creature", creature.object());
        assertEquals("hits", creature.verb("hit"));
        assertEquals("is", creature.verb("are"));
        assertEquals("misses", creature.verb("miss"));
        assertTrue(creature.applyEffect(EffectType.STUNNED, 2, 1).toString().length() > 0);
        assertTrue(creature.isHelpless());
        assertFalse(creature.rangedAttack() != null);
        assertFalse(creature.isPlayer());
        assertEquals("test creature@(1,1) 10/10", creature.toString());
    }

    @Test
    void invalidCreatureValuesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TestCreature(new Position(0, 0), 0));
        TestCreature creature = new TestCreature(new Position(0, 0), 10);
        assertThrows(IllegalArgumentException.class, () -> creature.setMaxHp(0));
        assertThrows(NullPointerException.class, () -> creature.setPosition(null));
    }
}
