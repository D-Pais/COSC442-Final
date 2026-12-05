package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LineOfSightTest {

    @Test
    void lineAndVisibilityCheckWorkAcrossWalls() {
        Floor floor = new Floor(7, 7, 0, "LOS");
        floor.fill(Terrain.FLOOR);
        floor.setTerrain(new Position(3, 3), Terrain.WALL);

        List<Position> line = LineOfSight.line(new Position(1, 1), new Position(5, 5));
        assertFalse(line.isEmpty());
        assertFalse(LineOfSight.isClear(floor, new Position(1, 1), new Position(5, 5)));
        assertTrue(LineOfSight.isClear(floor, new Position(1, 1), new Position(2, 2)));
        assertFalse(LineOfSight.trajectory(floor,
                new Position(1, 1), new Position(2, 2), 3).isEmpty());
    }
}
