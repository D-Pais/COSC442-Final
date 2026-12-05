package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MessageLogTest {

    @Test
    void repeatedMessagesAndCapacityWork() {
        MessageLog log = new MessageLog(2);
        log.add(1, "Hit");
        log.add(1, "Hit");
        log.add(2, "Miss");
        assertEquals(2, log.size());
        assertEquals("Hit (x2)", log.all().get(0).display());
        assertEquals("Miss", log.lastText());
    }

    @Test
    void ignoresBlankAndValidatesCapacity() {
        MessageLog log = new MessageLog(1);
        log.add(1, " ");
        assertEquals(0, log.size());
        assertNull(log.lastText());
        assertThrows(IllegalArgumentException.class, () -> new MessageLog(0));
    }
}
