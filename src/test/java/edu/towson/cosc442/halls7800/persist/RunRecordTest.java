package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import java.util.List;
import org.junit.jupiter.api.Test;

class RunRecordTest {

    @Test
    void textRoundTripPreservesFieldsAndActions() {
        RunRecord record = new RunRecord(123L, Difficulty.GRADUATE, "Ada\nLovelace",
                List.of("M:NORTH", "U:2"));

        RunRecord parsed = RunRecord.parse(record.toText());
        assertEquals(123L, parsed.seed());
        assertEquals(Difficulty.GRADUATE, parsed.difficulty());
        assertEquals("Ada Lovelace", parsed.playerName());
        assertEquals(List.of("M:NORTH", "U:2"), parsed.actions());
    }

    @Test
    void parseRejectsMalformedHeadersAndVersions() {
        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse("bad"));
        assertThrows(NumberFormatException.class,
                () -> RunRecord.parse("HALLS7800-RUN x\nseed=1\ndifficulty=UNDERGRADUATE\nname=Ada"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 2\nseed=1\ndifficulty=UNDERGRADUATE\nname=Ada"));
    }

    @Test
    void constructorCopiesAndProtectsActions() {
        java.util.ArrayList<String> actions = new java.util.ArrayList<>(List.of("W"));
        RunRecord record = new RunRecord(1L, Difficulty.UNDERGRADUATE, "Ada", actions);
        actions.clear();
        assertEquals(List.of("W"), record.actions());
        assertThrows(UnsupportedOperationException.class, () -> record.actions().add("M:EAST"));
    }
}
