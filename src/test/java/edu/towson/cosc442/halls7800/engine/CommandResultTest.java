package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandResultTest {

    @Test
    void factoriesAndValidationWork() {
        CommandResult acted = CommandResult.acted(100, "Done");
        assertTrue(acted.performed());
        assertEquals(100, acted.timeCost());
        assertEquals("Done", acted.message());
        CommandResult rejected = CommandResult.rejected("No");
        assertFalse(rejected.performed());
        assertEquals(0, rejected.timeCost());
        assertThrows(IllegalArgumentException.class,
                () -> new CommandResult(true, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new CommandResult(false, 1, null));
    }
}
