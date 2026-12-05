package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayToolTest {

    @TempDir
    Path dir;

    @Test
    void replayOptionsPrintSummaryAndMap() throws Exception {
        Path recordPath = dir.resolve("run.txt");
        Files.writeString(recordPath,
                new RunRecord(42L, Difficulty.UNDERGRADUATE, "Ada", List.of("W")).toText());
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        int code = ReplayTool.run(new String[]{
                recordPath.toString(), "--steps=1", "--map", "--log=3"
        }, out);

        String text = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, code);
        assertTrue(text.contains("The Halls of 7800"));
        assertTrue(text.contains("Actions replayed"));
        assertTrue(text.contains("Last messages"));
    }

    @Test
    void missingRecordReturnsError() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        int code = ReplayTool.run(new String[]{dir.resolve("missing.txt").toString()}, out);
        assertEquals(1, code);
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }
}
