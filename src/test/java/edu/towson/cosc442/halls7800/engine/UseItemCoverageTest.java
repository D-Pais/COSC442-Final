package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class UseItemCoverageTest {

    private static GameSession session() {
        return new GameSession(81L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    private static int addItem(GameSession game, Object item) {
        edu.towson.cosc442.halls7800.item.Item itemValue =
                (edu.towson.cosc442.halls7800.item.Item) item;
        game.player().inventory().add(itemValue);
        return game.player().inventory().indexOf(itemValue);
    }

    @Test
    void hastePoisonBlindnessAndFirePotionsApplyEffects() {
        for (Potion.Kind kind : new Potion.Kind[] {
                Potion.Kind.HASTE, Potion.Kind.POISON,
                Potion.Kind.BLINDNESS, Potion.Kind.LIQUID_FIRE
        }) {
            GameSession game = session();
            int slot = addItem(game, new Potion(kind, 1));
            assertTrue(game.submit(new UseItemCommand(slot)).performed());
        }
    }

    @Test
    void scrollKindsReadAndApplyTheirEffects() {
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            GameSession game = session();
            int slot = addItem(game, new Scroll(kind, 1));
            assertTrue(game.submit(new UseItemCommand(slot)).performed());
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
