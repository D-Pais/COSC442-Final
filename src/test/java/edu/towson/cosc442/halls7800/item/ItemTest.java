package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ItemTest {

    @Test
    void articleAndBaseItemBehaviorWork() {
        assertEquals("an", Item.article("apple"));
        assertEquals("a", Item.article("dagger"));
        assertEquals("a", Item.article(""));

        Potion potion = new Potion(Potion.Kind.HEALING, 3);
        Identification id = new Identification(new SplitMixRng(11L));
        assertTrue(potion.isStackable());
        assertTrue(potion.canStackWith(new Potion(Potion.Kind.HEALING, 1)));
        assertFalse(potion.canStackWith(new Potion(Potion.Kind.POISON, 1)));
        assertEquals("3 " + potion.pluralName(id), potion.describe(id));
    }

    @Test
    void quantitySplitAndValidationAreChecked() {
        Gold gold = new Gold(5);
        assertTrue(gold.isStackable());
        assertTrue(gold.canStackWith(new Gold(2)));
        Item split = gold.split(2);
        assertEquals(3, gold.quantity());
        assertEquals(2, split.quantity());
        assertThrows(IllegalArgumentException.class, () -> gold.split(0));
        assertThrows(IllegalArgumentException.class, () -> gold.split(3));
        assertThrows(IllegalArgumentException.class, () -> gold.setQuantity(0));
        assertThrows(IllegalArgumentException.class, () -> new Potion(Potion.Kind.HEALING, 0));
    }

    @Test
    void equippablesWeaponsArmorAndWandsExposeTheirState() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        weapon.addUpgrade(-1);
        assertTrue(weapon.isCursed());
        weapon.removeCurse();
        assertFalse(weapon.isCursed());
        assertEquals(ItemCategory.WEAPON, weapon.category());
        assertTrue(weapon.value() > 0);

        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        assertTrue(wand.useCharge());
        assertEquals(2, wand.charges());
        assertFalse(wand.tickRecharge());
        assertThrows(IllegalArgumentException.class, () -> new Wand(Wand.Kind.FIREBOLT, 0));
    }

    @Test
    void keyAndQuestItemsHaveDistinctCategoriesAndNames() {
        KeyItem key = new KeyItem(3);
        assertTrue(key.isMaster() == false);
        assertTrue(key.opens(3));
        assertFalse(key.opens(4));
        assertEquals(ItemCategory.KEY, key.category());

        QuestItem page = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1);
        assertEquals(ItemCategory.QUEST, page.category());
    }

    @Test
    void identificationLearnsKindsAndRevealsItems() {
        Identification id = new Identification(new SplitMixRng(7L));
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        Scroll scroll = new Scroll(Scroll.Kind.INTROSPECTION, 1);
        assertFalse(id.isIdentified(potion));
        id.identify(potion);
        assertTrue(id.isKnown(Potion.Kind.HEALING));
        assertTrue(id.isIdentified(potion));
        assertFalse(id.isIdentified(scroll));
        id.identify(scroll);
        assertTrue(id.isKnown(Scroll.Kind.INTROSPECTION));
    }
}
