package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class MoveCommandTest {

    @Test
    void moveEncodesAndMovesInDirection() {
        GameSession game = new GameSession(105L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        MoveCommand command = new MoveCommand(Direction.EAST);
        assertEquals("M:EAST", command.encode());
        assertTrue(game.submit(command).performed());
        assertEquals(2, game.player().position().x());
    }
}
