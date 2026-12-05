package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class EventBusTest {

    @Test
    void subscribePublishAndUnsubscribeWork() {
        EventBus bus = new EventBus();
        int[] received = {0};
        GameEventListener listener = event -> received[0]++;
        bus.subscribe(listener);
        assertEquals(1, bus.listenerCount());
        bus.publish(new GameEvent(GameEvent.Type.MESSAGE, "Hi",
                new Position(1, 1), 0));
        assertEquals(1, received[0]);
        assertEquals(true, bus.unsubscribe(listener));
        assertEquals(0, bus.listenerCount());
        assertFalse(bus.unsubscribe(listener));
        assertThrows(NullPointerException.class,
                () -> bus.subscribe(null));
    }
}
