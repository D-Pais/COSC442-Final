package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void addRemoveContainsAndCapacityBranchesWork() {
        Inventory pack = new Inventory(2);
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        Potion poison = new Potion(Potion.Kind.POISON, 1);

        assertTrue(pack.canAdd(healing));
        assertTrue(pack.add(healing));
        assertTrue(pack.add(poison));
        assertTrue(pack.isFull());
        assertFalse(pack.canAdd(new Potion(Potion.Kind.SHIELDING, 1)));
        assertTrue(pack.contains(healing));
        assertEquals(1, pack.indexOf(poison));

        assertEquals(healing, pack.removeOne(healing));
        assertFalse(pack.contains(healing));
        assertEquals(1, pack.size());
        assertEquals(2, pack.capacity());
        assertEquals(null, pack.get(10));
    }

    @Test
    void removeSplitAndTypedLookupWork() {
        Inventory pack = new Inventory();
        Potion potion = new Potion(Potion.Kind.HEALING, 5);
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        pack.add(potion);
        pack.add(wand);

        assertEquals(2, pack.size());
        assertEquals(1, pack.ofType(Wand.class).size());
        assertEquals(1, pack.ofType(Potion.class).size());
        Item removed = pack.remove(potion, 2);
        assertEquals(2, removed.quantity());
        assertEquals(3, potion.quantity());

        assertEquals(0, Inventory.indexFor(Inventory.letterFor(0)));
        assertEquals(-1, Inventory.indexFor('?'));
    }
}
