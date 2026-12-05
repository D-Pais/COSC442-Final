package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class WaitCommandTest {

    @Test
    void waitEncodesAndActs() {
        GameSession game = new GameSession(111L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        WaitCommand command = new WaitCommand();
        assertEquals("W", command.encode());
        assertTrue(game.submit(command).performed());
    }
}
