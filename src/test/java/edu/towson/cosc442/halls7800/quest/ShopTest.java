package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void stockAndStaticPricesCoverItems() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(12L));
        assertEquals(12, shop.stock().size());
        assertTrue(Shop.buyPrice(new Gold(2)) > 0);
        assertEquals(0, Shop.sellPrice(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));
        assertTrue(Shop.label(new Potion(Potion.Kind.HEALING, 1)).contains("potion"));
    }

    @Test
    void buyRejectsBadIndexAndInsufficientGold() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(1L));
        Player player = new Player("Ada", new Position(1, 1));
        Identification id = new Identification(new SplitMixRng(2L));
        assertTrue(shop.buy(-1, player, id).contains("Don't"));
        assertTrue(shop.buy(shop.stock().size(), player, id).contains("Don't"));
        assertTrue(shop.buy(0, player, id).contains("Come back"));
    }

    @Test
    void sellingRequiresOwnedUnequippedSellableItem() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(3L));
        Player player = new Player("Ada", new Position(1, 1));
        Identification id = new Identification(new SplitMixRng(4L));
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(shop.sell(potion, player, id).contains("don't"));

        player.inventory().add(potion);
        assertTrue(shop.sell(potion, player, id).contains("sell"));
        assertFalse(player.inventory().contains(potion));
    }

    @Test
    void fullPackPurchaseKeepsGoldAndStock() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(5L));
        Player player = new Player("Ada", new Position(1, 1));
        player.addGold(1000);
        for (int i = 0; i < player.inventory().capacity(); i++) {
            player.inventory().add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        }
        Identification id = new Identification(new SplitMixRng(6L));
        int stockBefore = shop.stock().size();

        String result = shop.buy(0, player, id);

        assertTrue(result.contains("pack's full"));
        assertEquals(1000, player.gold());
        assertEquals(stockBefore, shop.stock().size());
    }
}
