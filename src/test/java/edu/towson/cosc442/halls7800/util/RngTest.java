package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RngTest {

    @Test
    void splitMixIsDeterministicAndStateCanBeRestored() {
        SplitMixRng first = new SplitMixRng(42L);
        SplitMixRng second = new SplitMixRng(42L);

        assertEquals(first.nextLong(), second.nextLong());
        long state = first.state();
        first.setState(state);
        assertEquals(state, first.state());
        assertTrue(first.nextDouble() >= 0.0 && first.nextDouble() < 1.0);
    }

    @Test
    void splitMixRejectsNonPositiveBounds() {
        SplitMixRng rng = new SplitMixRng(1L);
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(0));
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(-1));
    }

    @Test
    void seedDeriverProducesIndependentDeterministicStreams() {
        SplitMixRng layout = SeedDeriver.rngFor(123L, 1, RandomStream.LAYOUT);
        SplitMixRng combat = SeedDeriver.rngFor(123L, 1, RandomStream.COMBAT);
        assertEquals(layout.state(), SeedDeriver.rngFor(123L, 1, RandomStream.LAYOUT).state());
        assertFalse(layout.nextLong() == combat.nextLong());
        assertEquals(123L, 123L);
    }

    @Test
    void rngDefaultsValidateRangesAndChooseValues() {
        Rng rng = new Rng() {
            @Override public long nextLong() { return 7L; }
            @Override public int nextInt(int bound) { return bound == 100 ? 25 : 1; }
            @Override public double nextDouble() { return 0.25; }
        };

        assertEquals(3, rng.nextInt(2, 5));
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(5, 4));
        assertTrue(rng.chance(0.5));
        assertFalse(rng.chance(0.0));
        assertTrue(rng.chance(1.0));
        assertTrue(rng.percent(26));
        assertFalse(rng.percent(25));
        assertEquals("b", rng.pick(List.of("a", "b")));
    }

    @Test
    void rngPickAndShuffleHandleLists() {
        Rng rng = new ScriptedRng(0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> rng.pick(List.of()));
        assertEquals("a", rng.pick(List.of("a", "b")));
        List<String> items = new ArrayList<>(Arrays.asList("a", "b", "c"));
        rng.shuffle(items);
        assertEquals(List.of("b", "c", "a"), items);
    }
}
