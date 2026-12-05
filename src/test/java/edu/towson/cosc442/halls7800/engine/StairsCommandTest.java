package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    @Test
    void encodesAndRejectsWrongStairDirection() {
        GameSession game = new GameSession(104L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        assertEquals("S:D", StairsCommand.descend().encode());
        assertEquals("S:U", StairsCommand.ascend().encode());
        assertTrue(StairsCommand.descend().isDown());
        assertFalse(StairsCommand.ascend().isDown());
        assertFalse(game.submit(StairsCommand.descend()).performed());
        assertFalse(game.submit(StairsCommand.ascend()).performed());
    }
}
