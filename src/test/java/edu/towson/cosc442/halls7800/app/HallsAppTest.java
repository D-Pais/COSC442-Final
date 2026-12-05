package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class HallsAppTest {

    private static long parseSeed(String seed) throws Exception {
        Method method = HallsApp.class.getDeclaredMethod("parseSeed", String.class);
        method.setAccessible(true);
        return (long) method.invoke(null, seed);
    }

    @Test
    void parseSeedSupportsNumbersRandomAndNames() throws Exception {
        assertEquals(42L, parseSeed("42"));
        assertEquals(42L, parseSeed("42"));
        assertTrue(parseSeed("random") >= 0);
        assertTrue(parseSeed("") >= 0);
    }

    @Test
    void parseSeedDerivedNameIsStable() throws Exception {
        assertEquals(parseSeed("Halls"), parseSeed("Halls"));
    }
}
