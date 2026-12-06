package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Position;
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
        assertTrue(new UseItemCommand(slot).execute(game).performed());
        assertTrue(game.player().effects().has(edu.towson.cosc442.halls7800.effect.EffectType.SHIELDED));

        game.player().takeDamage(5);
        int hpBeforeFood = game.player().hp();
        Food food = null;
        for (Food.Kind kind : Food.Kind.values()) {
            boolean alreadyInPack = game.player().inventory().items().stream()
                    .anyMatch(item -> item instanceof Food existing && existing.kind() == kind);
            if (!alreadyInPack) {
                food = new Food(kind, 1);
                break;
            }
        }
        assertNotNull(food);
        assertTrue(game.player().inventory().add(food));
        slot = game.player().inventory().indexOf(food);
        assertTrue(new UseItemCommand(slot).execute(game).performed());
        assertEquals(Player.MAX_SATIETY, game.player().satiety());
        assertEquals(hpBeforeFood + food.kind().healing(), game.player().hp());

        Scroll doc = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(doc);
        slot = game.player().inventory().indexOf(doc);
        assertTrue(new UseItemCommand(slot).execute(game).performed());
        assertTrue(game.floor().isExplored(new Position(4, 1)));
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

        Armor armor = new Armor(Armor.Kind.LEATHER, 0, false);
        game.player().inventory().add(armor);
        slot = game.player().inventory().indexOf(armor);
        CommandResult equipped = new UseItemCommand(slot).execute(game);
        assertTrue(equipped.performed());
        assertEquals(game.player().actionCost() * 2, equipped.timeCost());
        assertTrue(armor.isKnown());
        assertTrue(game.player().wornArmor() == armor);
        assertTrue(new UseItemCommand(slot).execute(game).performed());
        assertNull(game.player().wornArmor());

        Armor cursed = new Armor(Armor.Kind.LEATHER, -1, true);
        game.player().inventory().add(cursed);
        game.player().setWornArmor(cursed);
        slot = game.player().inventory().indexOf(armor);
        assertFalse(new UseItemCommand(slot).execute(game).performed());
        assertTrue(game.player().wornArmor() == cursed);
    }
}
