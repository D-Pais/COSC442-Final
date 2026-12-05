package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveStoreTest {

    @TempDir
    Path dir;

    @Test
    void runAndTableRoundTrips() throws Exception {
        SaveStore store = new SaveStore(dir);
        RunRecord record = new RunRecord(42L, Difficulty.UNDERGRADUATE, "Ada", java.util.List.of("W"));

        assertFalse(store.hasSavedRun());
        store.saveRun(record);
        assertTrue(store.hasSavedRun());
        assertEquals(record, store.loadRun().orElseThrow());
        store.saveLastRun(record);
        assertEquals(record, store.loadLastRun().orElseThrow());

        store.deleteRun();
        assertFalse(store.hasSavedRun());

        HighScoreTable table = new HighScoreTable();
        table.add(new HighScoreTable.Entry(900, "Ada", 5, edu.towson.cosc442.halls7800.engine.GamePhase.VICTORY,
                Difficulty.GRADUATE, 100, 42L, "2026-12-04"));
        store.saveScores(table);
        assertEquals("Ada", store.loadScores().entries().get(0).name());
    }

    @Test
    void lifetimeAndAchievementsRoundTrips() throws Exception {
        SaveStore store = new SaveStore(dir);
        LifetimeStats stats = LifetimeStats.parse("runs=2\nwins=1\ntotalKills=10");
        store.saveLifetimeStats(stats);
        assertEquals(2, store.loadLifetimeStats().runs());

        Set<Achievement> fresh = store.recordAchievements(Set.of(Achievement.COMMENCEMENT, Achievement.HELLO_WORLD));
        assertEquals(2, fresh.size());
        assertEquals(fresh, store.loadAchievements());
        assertTrue(store.recordAchievements(Set.of(Achievement.COMMENCEMENT)).isEmpty());

        Files.writeString(dir.resolve(SaveStore.ACHIEVEMENTS), "UNKNOWN\nCOMMENCEMENT\n");
        assertTrue(store.loadAchievements().contains(Achievement.COMMENCEMENT));
    }

    @Test
    void directoryAndMissingFilesHaveSafeDefaults() {
        SaveStore store = new SaveStore(dir);
        assertEquals(dir, store.directory());
        assertTrue(store.loadScores().entries().isEmpty());
        assertEquals(0, store.loadLifetimeStats().runs());
        assertTrue(store.loadAchievements().isEmpty());
        assertTrue(store.loadRun().isEmpty());
        assertTrue(store.loadLastRun().isEmpty());
    }

    @Test
    void standardStoreUsesSystemPropertyOverride() {
        String old = System.getProperty("halls7800.home");
        System.setProperty("halls7800.home", dir.toString());
        try {
            assertEquals(dir, SaveStore.standard().directory());
        } finally {
            if (old == null) {
                System.clearProperty("halls7800.home");
            } else {
                System.setProperty("halls7800.home", old);
            }
        }
    }
}
