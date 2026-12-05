package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MessageAndEventTest {

    @Test
    void commandResultFactoriesAndValidationWork() {
        CommandResult acted = CommandResult.acted(100, "Moved");
        assertEquals(true, acted.performed());
        assertEquals(100, acted.timeCost());
        assertEquals("Moved", acted.message());
        assertEquals(false, CommandResult.rejected("No").performed());
        assertThrows(IllegalArgumentException.class, () -> new CommandResult(true, 0, null));
        assertThrows(IllegalArgumentException.class, () -> new CommandResult(false, 1, null));
    }

    @Test
    void messageLogRepeatsCapsAndReturnsRecentEntries() {
        MessageLog log = new MessageLog(2);
        log.add(1, "Hello");
        log.add(1, "Hello");
        log.add(2, "World");
        log.add(3, "Final");

        assertEquals(2, log.size());
        assertEquals("World", log.all().get(0).display());
        assertEquals("Final", log.lastText());
        assertEquals(1, log.recent(1).size());
        log.add(4, " ");
        assertNull(new MessageLog(1).lastText());
    }

    @Test
    void eventBusPublishesToSubscribedListeners() {
        EventBus bus = new EventBus();
        int[] turns = {0};
        bus.subscribe(event -> {
            if (event.type() == GameEvent.Type.TURN_ENDED) {
                turns[0]++;
            }
        });
        bus.publish(new GameEvent(GameEvent.Type.TURN_ENDED,
                null, new Position(1, 1), 0));
        assertEquals(1, turns[0]);
    }

    @Test
    void gameEventAndDifficultyBasicsAreAvailable() {
        GameEvent event = new GameEvent(GameEvent.Type.FLOOR_CHANGED,
                null, new Position(3, 4), 2);
        assertEquals(GameEvent.Type.FLOOR_CHANGED, event.type());
        assertEquals(new Position(3, 4), event.position());
        assertEquals(2, event.depth());
    }
}
