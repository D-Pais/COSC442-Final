package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class UseItemCoverageTest {

    private static GameSession session() {
        return new GameSession(81L, new FixedFloorSource()
                .add("Long room", "##############", "#@...........#", "#............#", "##############"),
                "Ada");
    }

    private static int addItem(GameSession game, Item item) {
        game.player().inventory().add(item);
        int slot = game.player().inventory().indexOf(item);
        if (slot >= 0) {
            return slot;
        }
        return game.player().inventory().items().stream()
                .filter(existing -> existing.canStackWith(item))
                .mapToInt(game.player().inventory().items()::indexOf)
                .findFirst()
                .orElse(-1);
    }

    @Test
    void hastePoisonBlindnessAndFirePotionsApplyEffects() {
        Potion.Kind[] kinds = {
                Potion.Kind.HASTE, Potion.Kind.POISON,
                Potion.Kind.BLINDNESS, Potion.Kind.LIQUID_FIRE};
        EffectType[] effects = {
                EffectType.HASTED, EffectType.POISONED,
                EffectType.BLINDED, EffectType.BURNING};
        for (int i = 0; i < kinds.length; i++) {
            GameSession game = session();
            Potion potion = new Potion(kinds[i], 1);
            int slot = addItem(game, potion);
            assertTrue(new UseItemCommand(slot).execute(game).performed());
            assertTrue(game.player().effects().has(effects[i]));
            assertTrue(game.identification().isKnown(kinds[i]));
            assertFalse(game.player().inventory().items().contains(potion));
        }
    }

    @Test
    void healingVitalityCleansingRegenerationAndConfusionPotionsApplyTheirRules() {
        GameSession healing = session();
        healing.player().takeDamage(10);
        healing.player().applyEffect(EffectType.POISONED, 5, 1);
        int hpBefore = healing.player().hp();
        new UseItemCommand(addItem(
                healing, new Potion(Potion.Kind.HEALING, 1))).execute(healing);
        assertTrue(healing.player().hp() > hpBefore);
        assertFalse(healing.player().effects().has(EffectType.POISONED));

        GameSession vitality = session();
        vitality.player().takeDamage(10);
        int maxHpBefore = vitality.player().maxHp();
        new UseItemCommand(addItem(
                vitality, new Potion(Potion.Kind.VITALITY, 1))).execute(vitality);
        assertEquals(maxHpBefore + 5, vitality.player().maxHp());
        assertEquals(vitality.player().maxHp(), vitality.player().hp());

        GameSession cleansing = session();
        cleansing.player().applyEffect(EffectType.POISONED, 5, 1);
        cleansing.player().applyEffect(EffectType.CONFUSED, 5, 0);
        new UseItemCommand(addItem(
                cleansing, new Potion(Potion.Kind.CLEANSING, 1))).execute(cleansing);
        assertFalse(cleansing.player().effects().has(EffectType.POISONED));
        assertFalse(cleansing.player().effects().has(EffectType.CONFUSED));

        GameSession regeneration = session();
        new UseItemCommand(addItem(
                regeneration, new Potion(Potion.Kind.REGENERATION, 1))).execute(regeneration);
        assertTrue(regeneration.player().effects().has(EffectType.REGENERATING));

        GameSession confusion = session();
        new UseItemCommand(addItem(
                confusion, new Potion(Potion.Kind.CONFUSION, 1))).execute(confusion);
        assertTrue(confusion.player().effects().has(EffectType.CONFUSED));
    }

    @Test
    void scrollKindsReadAndApplyTheirEffects() {
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            GameSession game = session();
            if (kind == Scroll.Kind.INTROSPECTION) {
                game.player().inventory().add(new Potion(Potion.Kind.POISON, 1));
            }
            if (kind == Scroll.Kind.CODE_REVIEW) {
                game.addMonster(new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false));
                game.refreshVisibility();
            }
            Weapon equipped = game.player().weapon();
            if (kind == Scroll.Kind.REFACTORING) {
                if (equipped == null) {
                    equipped = new Weapon(Weapon.Kind.DAGGER, 0, false);
                    game.player().inventory().add(equipped);
                    game.player().setWeapon(equipped);
                }
                equipped.addUpgrade(-1 - equipped.upgrade());
            }
            Weapon cursed = null;
            if (kind == Scroll.Kind.DEBUGGING) {
                cursed = new Weapon(Weapon.Kind.DAGGER, -2, false);
                game.player().inventory().add(cursed);
            }
            Position before = game.player().position();
            Position revealed = new Position(12, 2);
            Scroll scroll = new Scroll(kind, 1);
            int slot = addItem(game, scroll);

            assertTrue(new UseItemCommand(slot).execute(game).performed());
            assertTrue(game.identification().knownScrolls().contains(kind));
            assertFalse(game.player().inventory().items().contains(scroll));
            if (kind == Scroll.Kind.INTROSPECTION) {
                assertTrue(game.identification().isKnown(Potion.Kind.POISON));
            } else if (kind == Scroll.Kind.REFACTORING) {
                assertEquals(0, equipped.upgrade());
                assertFalse(equipped.isCursed());
            } else if (kind == Scroll.Kind.DEBUGGING) {
                assertEquals(0, cursed.upgrade());
                assertTrue(cursed.isKnown());
            } else if (kind == Scroll.Kind.DOCUMENTATION) {
                assertTrue(game.floor().isExplored(revealed));
            } else if (kind == Scroll.Kind.CONTEXT_SWITCHING) {
                assertFalse(before.equals(game.player().position()));
                assertTrue(before.distanceTo(game.player().position()) > 5);
            } else if (kind == Scroll.Kind.CODE_REVIEW) {
                assertEquals(UseItemCommand.FEAR_TURNS, game.monsters().get(0).fearTurns());
            }
        }
    }

    @Test
    void throwAndWandCommandsUseVisibleTargets() {
        GameSession thrown = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);
        thrown.addMonster(rat);
        thrown.refreshVisibility();
        int dartSlot = addItem(thrown, new ThrownWeapon(ThrownWeapon.Kind.DART, 3));
        assertTrue(thrown.submit(new ThrowCommand(dartSlot)).performed());

        GameSession zapped = session();
        Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN,
                new Position(3, 1), false);
        zapped.addMonster(goblin);
        zapped.refreshVisibility();
        int wandSlot = addItem(zapped, new Wand(Wand.Kind.FIREBOLT, 3));
        assertTrue(zapped.submit(new UseItemCommand(wandSlot)).performed());
        assertTrue(zapped.player().position().equals(new Position(1, 1)));
    }

    @Test
    void consumablesAndScrollsRejectBlindUseWhereAppropriate() {
        GameSession game = session();
        game.player().applyEffect(EffectType.BLINDED, 5, 0);
        int slot = addItem(game, new Scroll(Scroll.Kind.DOCUMENTATION, 1));
        assertTrue(!game.submit(new UseItemCommand(slot)).performed());
    }
}
