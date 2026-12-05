package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    @Test
    void encodesAndRejectsMissingDoor() {
        GameSession game = new GameSession(101L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        assertEquals("X:EAST", new CloseDoorCommand(Direction.EAST).encode());
        assertFalse(game.submit(new CloseDoorCommand(Direction.EAST)).performed());
    }
}
