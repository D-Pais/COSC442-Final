package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void igniteStartsTimedFireOnTallGrass() {
        GameSession game = new GameSession(109L, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#######"), "Ada");
        Position grass = new Position(2, 1);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        assertTrue(Hazards.ignite(game, grass));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
    }
}
