package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class PotionTest {

    @Test
    void potionIdentityStackingAndValueWork() {
        Potion potion = new Potion(Potion.Kind.HEALING, 3);
        Identification id = new Identification(new SplitMixRng(1L));
        assertEquals(Potion.Kind.HEALING, potion.kind());
        assertTrue(potion.isStackable());
        assertTrue(potion.canStackWith(new Potion(Potion.Kind.HEALING, 1)));
        assertEquals(3, potion.quantity());
        assertTrue(potion.name(id).length() > 0);
    }
}
