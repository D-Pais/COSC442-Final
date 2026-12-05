package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.FloorParser;
import org.junit.jupiter.api.Test;

class FloorValidatorTest {

    @Test
    void validSimpleFloorHasNoProblems() {
        Floor floor = FloorParser.parse("Valid", 1,
                "#######",
                "#<....#",
                "#.....#",
                "#.....#",
                "#....>#",
                "#######");
        floor.addRoom(new edu.towson.cosc442.halls7800.world.Room(
                0, 1, 1, 5, 4));
        assertTrue(new FloorValidator().validate(floor, true).isEmpty());
    }

    @Test
    void rejectsMissingStairsAndBorderOpenTiles() {
        Floor floor = FloorParser.parse("Invalid", 1,
                ".#@.", "#..#", "#..#", "####");
        assertFalse(new FloorValidator().validate(floor, true).isEmpty());
    }
}
