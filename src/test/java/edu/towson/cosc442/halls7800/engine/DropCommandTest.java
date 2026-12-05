package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.Test;

class DropCommandTest {

    @Test
    void dropsItemAndRejectsMissingSlot() {
        GameSession game = new GameSession(102L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertTrue(game.submit(new DropCommand(slot)).performed());
        assertTrue(game.itemsAt(game.player().position()).contains(potion));
        assertFalse(game.submit(new DropCommand(100)).performed());
    }
}
