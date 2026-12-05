package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Floor;
import org.junit.jupiter.api.Test;

class SourceTest {

    @Test
    void tutorialSourceCreatesAndPopulatesOneFloor() {
        TutorialFloorSource source = new TutorialFloorSource();
        Floor floor = source.createFloor(0);
        FloorContents contents = source.populate(floor);
        assertEquals("Orientation Hall", floor.name());
        assertEquals(0, source.deepestDepth());
        assertTrue(source.isTutorial());
        assertTrue(source.welcomeMessage().contains("Orientation"));
        assertEquals(9, contents.npcs().size());
        assertEquals(1, contents.monsters().size());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(1));
    }

    @Test
    void proceduralSourceCreatesAtriumGeneratedAndSanctumFloors() {
        ProceduralFloorSource source = new ProceduralFloorSource(42L, Difficulty.UNDERGRADUATE);
        assertEquals(42L, source.runSeed());
        assertEquals(10, source.deepestDepth());
        assertEquals("The Atrium of 7800", source.createFloor(0).name());
        assertTrue(source.createFloor(3).width() > 0);
        assertEquals("The Sanctum", source.createFloor(10).name());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(-1));
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(11));
    }

    @Test
    void gameFactoryCreatesRegularAndTutorialSessions() {
        GameSession regular = GameFactory.newGame(7L, "Ada", Difficulty.GRADUATE);
        assertEquals("Ada", regular.player().name());
        assertEquals(Difficulty.GRADUATE, regular.difficulty());

        GameSession namedDefault = GameFactory.newGame(8L);
        assertEquals(GameFactory.DEFAULT_PLAYER_NAME, namedDefault.player().name());
        GameSession tutorial = GameFactory.newTutorial("Ada");
        assertTrue(tutorial.isTutorial());
        assertEquals(0, tutorial.depth());
    }
}
