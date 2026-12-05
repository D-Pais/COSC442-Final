package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AsciiRendererTest {

    @Test
    void rendersTerrainPlayerAndOverlays() {
        Floor floor = new Floor(3, 3, 0, "Test");
        floor.fill(Terrain.WALL);
        floor.setTerrain(new Position(1, 0), Terrain.FLOOR);
        floor.revealAll();

        String text = AsciiRenderer.render(floor, new Position(1, 0), false,
                Map.of(new Position(1, 1), 'M'));
        assertEquals('@', text.charAt(1));
        assertTrue(text.contains("M"));
        assertEquals(3, text.split("\n", -1).length);
    }

    @Test
    void fogOfWarAndMissingPlayerWork() {
        Floor floor = new Floor(3, 3, 0, "Test");
        floor.fill(Terrain.FLOOR);
        String text = AsciiRenderer.render(floor, null, true);
        assertTrue(text.chars().allMatch(c -> c == ' ' || c == '\n'));
        assertFalse(text.contains("@"));
    }
}
