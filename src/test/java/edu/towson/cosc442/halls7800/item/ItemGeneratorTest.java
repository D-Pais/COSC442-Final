package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ItemGeneratorTest {

    @Test
    void randomGeneratorsProduceValidItems() {
        ItemGenerator generator = new ItemGenerator();
        SplitMixRng rng = new SplitMixRng(42L);
        assertNotNull(generator.randomPotion(rng));
        assertNotNull(generator.randomScroll(rng));
        assertNotNull(generator.randomFood(rng));
        assertNotNull(generator.randomWeapon(5, rng));
        assertNotNull(generator.randomArmor(5, rng));
        assertNotNull(generator.randomThrown(5, rng));
        assertNotNull(generator.randomWand(rng));
        assertNotNull(generator.randomItem(5, rng));
    }

    @Test
    void upgradeGoldAndStartingKitRulesWork() {
        ItemGenerator generator = new ItemGenerator();
        assertTrue(generator.rollUpgrade(0, new SplitMixRng(1L)) >= -2);
        assertTrue(generator.rollUpgrade(20, new SplitMixRng(2L)) <= 8);
        Gold gold = generator.gold(3, new SplitMixRng(3L));
        assertTrue(gold.quantity() >= 26);
        assertEquals(5, generator.startingKit().size());
    }

    @Test
    void categoryTableAndMonsterDropBranchesAreAvailable() {
        ItemGenerator generator = new ItemGenerator();
        assertTrue(generator.categoryTable(0).totalWeight() > 0);
        for (int seed = 0; seed < 20; seed++) {
            generator.monsterDrop(3, new SplitMixRng(seed));
        }
    }
}
