package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameEvent;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class TuneAndAudioPlayerTest {

    @Test
    void tuneParsingAndMidiNamesWork() {
        assertEquals(60, Tune.midiOf("C4"));
        assertEquals(61, Tune.midiOf("C#4"));
        assertEquals(69, Tune.midiOf("A4"));
        List<Tune.Note> notes = Tune.parse("C4:2 R:1 | G4:3");
        assertEquals(3, notes.size());
        assertEquals(-1, notes.get(1).midi());
        assertEquals(6, Tune.lengthOf("C4:2 R:1 | G4:3"));
    }

    @Test
    void everyTuneRendersAndLoopsMetadataIsAvailable() {
        for (Tune tune : Tune.values()) {
            assertNotNull(tune);
            assertTrue(tune.render(0.1).length > 0);
        }
        assertTrue(Tune.TITLE.loops());
        assertTrue(!Tune.VICTORY.loops());
    }

    @Test
    void tuneSelectionCoversTutorialZonesAndGameOutcomes() {
        GameSession tutorial = new GameSession(1L, new TutorialFloorSourceForTest(),
                "Ada");
        assertEquals(Tune.TUTORIAL, Tune.forSession(tutorial));

        GameSession regular = new GameSession(2L, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Ada");
        assertEquals(Tune.ATRIUM, Tune.forSession(regular));
    }

    @Test
    void audioEventMappingsCoverCommonEvents() {
        assertEquals(Sound.HIT, AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.ATTACK_HIT, null, new Position(1, 1), 1)));
        assertEquals(Sound.POTION, AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.POTION_DRUNK, null, new Position(1, 1), 1)));
        assertEquals(Sound.TRAP, AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.TRAP_TRIGGERED, null, new Position(1, 1), 1)));
        assertEquals(Sound.TALK, AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.TALKED, "Shopkeeper", new Position(1, 1), 1)));
        assertEquals(Sound.TURTLES, AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.TALKED, "Zombie Kid", new Position(1, 1), 1)));
        assertNull(AudioPlayer.soundFor(
                new GameEvent(GameEvent.Type.GAME_OVER, null, new Position(1, 1), 1)));
    }

    private static final class TutorialFloorSourceForTest
            extends edu.towson.cosc442.halls7800.gen.FixedFloorSource {
        private TutorialFloorSourceForTest() {
            add("Tutorial", "#####", "#@..#", "#####");
        }
        @Override public boolean isTutorial() {
            return true;
        }
    }
}
