package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void missingSlotIsRejected() {
        GameSession game = new GameSession(107L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        assertFalse(game.submit(new ThrowCommand(100)).performed());
    }
}
