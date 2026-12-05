package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.engine.CloseDoorCommand;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.world.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class InputMapperTest {

    @Test
    void mapsCardinalDiagonalAndUtilityKeys() {
        assertEquals(Direction.NORTH,
                assertInstanceOf(MoveCommand.class, InputMapper.fromKey(KeyCode.W)).direction());
        assertEquals(Direction.NORTH_WEST,
                assertInstanceOf(MoveCommand.class, InputMapper.fromKey(KeyCode.Q)).direction());
        assertInstanceOf(WaitCommand.class, InputMapper.fromKey(KeyCode.SPACE));
        assertInstanceOf(CloseDoorCommand.class, InputMapper.fromKey(KeyCode.X));
        assertInstanceOf(PickUpCommand.class, InputMapper.fromKey(KeyCode.G));
        assertInstanceOf(SearchCommand.class, InputMapper.fromKey(KeyCode.F));
        assertInstanceOf(StairsCommand.class, InputMapper.fromKey(KeyCode.PAGE_DOWN));
        assertNull(InputMapper.fromKey(KeyCode.ESCAPE));
    }

    @Test
    void mapsTypedStairsAndDirections() {
        assertInstanceOf(StairsCommand.class, InputMapper.fromTyped(">"));
        assertInstanceOf(StairsCommand.class, InputMapper.fromTyped("<"));
        assertNull(InputMapper.fromTyped("?"));
        assertEquals(Direction.SOUTH,
                InputMapper.directionFor(KeyCode.DOWN));
        assertNull(InputMapper.directionFor(KeyCode.G));
    }
}
