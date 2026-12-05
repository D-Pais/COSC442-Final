package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CommandTest {

    private static GameSession session() {
        return new GameSession(17L, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#.....#", "#######"), "Ada");
    }

    @Test
    void movementPickupAndWaitCommandsRun() {
        GameSession game = session();
        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertTrue(game.submit(new WaitCommand()).performed());
        assertFalse(game.submit(new PickUpCommand()).performed());
        assertEquals("M:EAST", new MoveCommand(Direction.EAST).encode());
        assertEquals("G", new PickUpCommand().encode());
        assertEquals("W", new WaitCommand().encode());
    }

    @Test
    void closeDoorAndSearchCommandsCoverRejections() {
        GameSession game = session();
        assertFalse(game.submit(CloseDoorCommand.nearest()).performed());
        assertTrue(game.submit(new SearchCommand()).performed());
        assertEquals("X:*", CloseDoorCommand.nearest().encode());
        assertEquals("X:EAST", new CloseDoorCommand(Direction.EAST).encode());
        assertEquals("F", new SearchCommand().encode());
    }

    @Test
    void stairsRejectAndAscendingAtHubRejectsWithoutDiploma() {
        GameSession game = session();
        assertFalse(game.submit(StairsCommand.descend()).performed());
        assertFalse(game.submit(StairsCommand.ascend()).performed());
        assertEquals("S:D", StairsCommand.descend().encode());
        assertEquals("S:U", StairsCommand.ascend().encode());
        assertTrue(StairsCommand.descend().isDown());
        assertFalse(StairsCommand.ascend().isDown());
    }

    @Test
    void pickupGoldUpdatesPurseAndStats() {
        GameSession game = session();
        Position start = game.player().position();
        game.placeItem(start, new Gold(25));
        CommandResult result = game.submit(new PickUpCommand());
        assertTrue(result.performed());
        assertEquals(25, game.player().gold());
        assertEquals(25, game.stats().goldCollected());
        assertTrue(game.itemsAt(start).isEmpty());
    }

    @Test
    void doorCloseCommandOpenAndCloseBranch() {
        GameSession game = session();
        Position door = new Position(2, 1);
        game.floor().setTerrain(door, Terrain.DOOR_OPEN);
        assertTrue(game.submit(new CloseDoorCommand(Direction.EAST)).performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(door));
    }
}
