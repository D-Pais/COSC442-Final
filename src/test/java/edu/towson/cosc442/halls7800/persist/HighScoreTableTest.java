package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import org.junit.jupiter.api.Test;

class HighScoreTableTest {

    private static HighScoreTable.Entry entry(String name, int score) {
        return new HighScoreTable.Entry(score, name, 3, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 500, 1L, "2026-11-09");
    }

    @Test
    void entriesAreKeptHighestFirst() {
        HighScoreTable table = new HighScoreTable();
        table.add(entry("Low", 100));
        int rank = table.add(entry("High", 900));

        assertEquals(1, rank);
        assertEquals("High", table.entries().get(0).name());
        assertTrue(table.qualifies(800));
    }

    @Test
    void tieBreakingUsesDepthThenTurns() {
        HighScoreTable table = new HighScoreTable();
        table.add(entry("Deep", 500));
        HighScoreTable.Entry shallow = new HighScoreTable.Entry(500, "Shallow", 2,
                GamePhase.DEAD, Difficulty.UNDERGRADUATE, 100, 2L, "2026-11-09");
        HighScoreTable.Entry deep = new HighScoreTable.Entry(500, "Deep", 4,
                GamePhase.DEAD, Difficulty.UNDERGRADUATE, 300, 3L, "2026-11-09");

        table.add(shallow);
        table.add(deep);

        assertEquals("Deep", table.entries().get(0).name());
        assertEquals(4, table.entries().get(0).depth());
    }

    @Test
    void entryTextRoundTripsAndMalformedLinesAreSkipped() {
        HighScoreTable.Entry entry = entry("Ada|Lovelace", 900);
        String line = entry.toLine();
        HighScoreTable.Entry parsed = HighScoreTable.Entry.fromLine(line);

        assertEquals("Ada/Lovelace", parsed.name());
        assertThrows(IllegalArgumentException.class, () -> HighScoreTable.Entry.fromLine("bad|line"));

        HighScoreTable table = HighScoreTable.parse(line + "\nbad|line\n");
        assertEquals(1, table.entries().size());
        assertFalse(table.entries().isEmpty());
    }

    @Test
    void tableKeepsOnlyCapacityEntries() {
        HighScoreTable table = new HighScoreTable();
        for (int score = 0; score < HighScoreTable.CAPACITY + 3; score++) {
            table.add(entry("Run" + score, score));
        }

        assertEquals(HighScoreTable.CAPACITY, table.entries().size());
        assertFalse(table.qualifies(0));
        assertThrows(UnsupportedOperationException.class,
                () -> table.entries().clear());
    }
}
