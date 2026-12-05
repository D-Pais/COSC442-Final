package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class GameEventTest {

    @Test
    void eventStoresTypeMessagePositionAndDepth() {
        GameEvent event = new GameEvent(GameEvent.Type.MESSAGE, "Hello",
                new Position(2, 3), 4);
        assertEquals(GameEvent.Type.MESSAGE, event.type());
        assertEquals("Hello", event.message());
        assertEquals(new Position(2, 3), event.position());
        assertEquals(4, event.depth());
    }
}
