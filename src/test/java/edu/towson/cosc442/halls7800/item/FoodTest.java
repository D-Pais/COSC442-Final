package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class FoodTest {

    @Test
    void foodKindQuantityAndNamingWork() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 2);
        assertEquals(Food.Kind.TRAIL_RATION, food.kind());
        assertTrue(food.isStackable());
        assertTrue(food.name(new Identification(new SplitMixRng(1L))).length() > 0);
    }
}
