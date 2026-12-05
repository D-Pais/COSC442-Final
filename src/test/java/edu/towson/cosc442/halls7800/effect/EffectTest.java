package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Creature;
import edu.towson.cosc442.halls7800.engine.Actor;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class EffectTest {

    private static final class TestCreature extends Creature {
        TestCreature() {
            super("test", new Position(1, 1), 20);
        }
        @Override public AttackProfile meleeAttack() {
            return AttackProfile.basic(5, 1, 2, 5, "hit");
        }
        @Override protected int act(GameSession session) { return 100; }
    }

    @Test
    void statusEffectExpirationAndValidationWork() {
        assertThrows(IllegalArgumentException.class,
                () -> new StatusEffect(EffectType.POISONED, 0, 1));
        StatusEffect effect = new StatusEffect(EffectType.POISONED, 3, 2);
        assertEquals(EffectType.POISONED, effect.type());
        assertEquals(3, effect.remaining());
        assertEquals(2, effect.magnitude());
        assertTrue(effect.toString().contains("Poison"));
    }

    @Test
    void stackingCancellingAndCostModifiersWork() {
        EffectManager effects = new EffectManager();
        assertEquals(EffectManager.Outcome.APPLIED, effects.apply(EffectType.HASTED, 3, 1));
        assertEquals(EffectManager.Outcome.APPLIED, effects.apply(EffectType.SLOWED, 2, 1));
        assertEquals(200, effects.modifyActionCost(100));
        assertEquals(EffectManager.Outcome.APPLIED,
                effects.apply(EffectType.BURNING, 3, 2));
        assertTrue(effects.has(EffectType.BURNING));
        assertThrows(IllegalArgumentException.class,
                () -> effects.apply(EffectType.BURNING, 0, 1));
    }

    @Test
    void shieldAbsorbTickAndCureBranchesWork() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.SHIELDED, 5, 4);
        assertEquals(1, effects.absorb(5));
        assertFalse(effects.has(EffectType.SHIELDED));
        assertEquals(5, effects.absorb(5));

        effects.apply(EffectType.POISONED, 2, 3);
        effects.apply(EffectType.REGENERATING, 2, 2);
        TestCreature owner = new TestCreature();
        owner.takeDamage(5);
        java.util.List<String> messages = effects.tick(owner, Terrain.FLOOR);
        assertFalse(messages.isEmpty());
        assertEquals(1, effects.cureHarmful());
        effects.clear();
        assertFalse(effects.has(EffectType.POISONED));
    }
}
