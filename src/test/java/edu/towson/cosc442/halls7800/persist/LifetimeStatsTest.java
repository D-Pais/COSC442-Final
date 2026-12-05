package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LifetimeStatsTest {

    @Test
    void emptyAndMalformedValuesStaySafe() {
        LifetimeStats stats = LifetimeStats.parse("runs=nope\nnot-a-line\nunknown=5");
        assertEquals(0, stats.runs());
        assertEquals(0, stats.winPercent());
        assertEquals(0, stats.averageTurns());
        assertNull(stats.mostCommonCause());
    }

    @Test
    void textRoundTripPreservesTotalsAndMaps() {
        LifetimeStats stats = LifetimeStats.parse(
                "runs=4\nwins=1\ndeaths=3\ntotalTurns=800\n"
                        + "totalKills=20\nbossesDefeated=2\ngoldCollected=500\n"
                        + "deepestDepth=6\nbestScore=9000\npotionsDrunk=3\nscrollsRead=2\n"
                        + "cause:traps=2\ncause:flames=1\n"
                        + "difficulty:UNDERGRADUATE=3\ndifficulty:GRADUATE=1");

        assertEquals(4, stats.runs());
        assertEquals(1, stats.wins());
        assertEquals(3, stats.deaths());
        assertEquals(25, stats.winPercent());
        assertEquals(200, stats.averageTurns());
        assertEquals(20, stats.totalKills());
        assertEquals(2, stats.bossesDefeated());
        assertEquals(500, stats.goldCollected());
        assertEquals(6, stats.deepestDepth());
        assertEquals(9000, stats.bestScore());
        assertEquals(3, stats.potionsDrunk());
        assertEquals(2, stats.scrollsRead());
        assertEquals("traps", stats.mostCommonCause());

        LifetimeStats parsed = LifetimeStats.parse(stats.toText());
        assertEquals(stats.runs(), parsed.runs());
        assertEquals(stats.goldCollected(), parsed.goldCollected());
        assertEquals(stats.causesOfDeath(), parsed.causesOfDeath());
        assertEquals(stats.runsByDifficulty(), parsed.runsByDifficulty());
        assertThrows(UnsupportedOperationException.class,
                () -> stats.causesOfDeath().clear());
    }

    @Test
    void unknownDifficultyAndCauseNamesDoNotBreakParsing() {
        LifetimeStats stats = LifetimeStats.parse(
                "cause:unknown=1\ndifficulty:FUTURE_LEVEL=2\ndifficulty:GRADUATE=1");
        assertEquals("unknown", stats.mostCommonCause());
        assertEquals(1, stats.runsByDifficulty().size());
    }
}
