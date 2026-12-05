package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class GoldTest {

    @Test
    void goldStacksAndDescribesItsAmount() {
        Gold gold = new Gold(25);
        assertTrue(gold.isStackable());
        assertTrue(gold.canStackWith(new Gold(5)));
        assertEquals(25, gold.quantity());
        assertTrue(gold.name(new Identification(new SplitMixRng(1L))).contains("gold"));
    }
}
