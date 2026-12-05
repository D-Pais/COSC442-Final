package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class SearchCommandTest {

    @Test
    void searchEncodesAndUsesATurn() {
        GameSession game = new GameSession(103L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        CommandResult result = game.submit(new SearchCommand());
        assertTrue(result.performed());
        assertEquals("F", new SearchCommand().encode());
    }
}
