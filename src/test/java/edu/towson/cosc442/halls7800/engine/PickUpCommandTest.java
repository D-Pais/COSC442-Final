package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void rejectsEmptyPileAndPicksUpGold() {
        GameSession game = new GameSession(106L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        assertFalse(game.submit(new PickUpCommand()).performed());
        game.placeItem(game.player().position(), new Gold(12));
        assertTrue(game.submit(new PickUpCommand()).performed());
        assertEquals(12, game.player().gold());
    }
}
