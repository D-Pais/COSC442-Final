package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

class DropAndUseItemTest {

    private static GameSession session() {
        return new GameSession(62L, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#######"), "Ada");
    }

    @Test
    void droppingMissingAndCursedEquippedItemsIsHandled() {
        GameSession game = session();
        assertFalse(game.submit(new DropCommand(100)).performed());
        Weapon cursed = new Weapon(Weapon.Kind.DAGGER, -1, true);
        game.player().inventory().add(cursed);
        game.player().setWeapon(cursed);
        int slot = game.player().inventory().indexOf(cursed);
        assertFalse(game.submit(new DropCommand(slot)).performed());
    }

    @Test
    void normalDropRemovesFromPackAndPlacesPile() {
        GameSession game = session();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertTrue(game.submit(new DropCommand(slot)).performed());
        assertTrue(game.itemsAt(game.player().position()).contains(potion));
    }

    @Test
    void potionFoodAndScrollBranchesCanBeUsed() {
        GameSession game = session();
        Potion shield = new Potion(Potion.Kind.SHIELDING, 1);
        game.player().inventory().add(shield);
        int slot = game.player().inventory().indexOf(shield);
        assertTrue(game.submit(new UseItemCommand(slot)).performed());
        assertTrue(game.player().effects().has(edu.towson.cosc442.halls7800.effect.EffectType.SHIELDED));

        Food food = new Food(Food.Kind.MYSTERY_MEAT, 1);
        game.player().inventory().add(food);
        slot = game.player().inventory().indexOf(food);
        assertTrue(game.submit(new UseItemCommand(slot)).performed());

        Scroll doc = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(doc);
        slot = game.player().inventory().indexOf(doc);
        assertTrue(game.submit(new UseItemCommand(slot)).performed());
    }

    @Test
    void equipmentAndWeaponBranchesCanBeToggled() {
        GameSession game = session();
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 1, true);
        game.player().inventory().add(weapon);
        int slot = game.player().inventory().indexOf(weapon);
        assertTrue(game.submit(new UseItemCommand(slot)).performed());
        assertTrue(game.player().weapon() == weapon);
        assertTrue(game.submit(new UseItemCommand(slot)).performed());
        assertTrue(game.player().weapon() == null);
    }
}
