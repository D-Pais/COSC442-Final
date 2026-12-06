package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.RoomType;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Zone;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomDecoratorTest {

    @Test
    void decoratesRoomsWithEntranceAndExitRoles() {
        Floor floor = new Floor(30, 20, 3, "Test");
        List<Room> rooms = new RoomPlacer().place(
                floor, Zone.UNDERCROFT, new SplitMixRng(11L));
        if (!rooms.isEmpty()) {
            new RoomDecorator().decorate(
                    floor, rooms, Zone.UNDERCROFT, new SplitMixRng(12L), false);
            assertTrue(rooms.stream().anyMatch(room -> room.role() == Room.Role.ENTRANCE));
        } else {
            assertEquals(0, rooms.size());
        }
    }

    @Test
    void decoratesGeneratedRoomsWithStairsAndInteriorTypes() {
        for (long seed = 1L; seed <= 8L; seed++) {
            Floor floor = new Floor(30, 20, 5, "Test");
            List<Room> rooms = new RoomPlacer().place(
                    floor, Zone.UNDERCROFT, new SplitMixRng(seed));
            assertFalse(rooms.isEmpty());
            new RoomDecorator().decorate(
                    floor, rooms, Zone.UNDERCROFT, new SplitMixRng(seed + 100L), true);
            assertNotNull(floor.entrance());
            assertTrue(rooms.stream().anyMatch(room -> room.role() == Room.Role.ENTRANCE));
        }
    }

    @Test
    void paintsPillaredFloodedOvergrownAndCollapsedRooms() {
        assertPainted(RoomType.PILLARED, 50, Terrain.PILLAR);
        assertPainted(RoomType.FLOODED, 60, Terrain.WATER);
        assertPainted(RoomType.OVERGROWN, 75, Terrain.TALL_GRASS);
        assertPainted(RoomType.COLLAPSED, 80, Terrain.RUBBLE);
    }

    @Test
    void assignsVaultAndHiddenRolesAndOpensTheirDoorStates() {
        Floor floor = new Floor(24, 12, 2, "Test");
        List<Room> rooms = connectedRooms(floor);
        Room vaultCandidate = rooms.get(1);
        Room hiddenCandidate = rooms.get(2);
        setDeadEnd(vaultCandidate, floor);
        setDeadEnd(hiddenCandidate, floor);

        new RoomDecorator().decorate(floor, rooms, Zone.UNDERCROFT,
                new ScriptedRng(scriptWithTail(0, 0, 0, 0, 0, 0, 0, 0)), false);

        assertEquals(Room.Role.ENTRANCE, rooms.get(0).role());
        Room vault = rooms.stream().filter(room -> room.role() == Room.Role.VAULT)
                .findFirst().orElse(null);
        Room hidden = rooms.stream().filter(room -> room.role() == Room.Role.HIDDEN)
                .findFirst().orElse(null);
        assertNotNull(vault);
        assertNotNull(hidden);
        assertEquals(Terrain.DOOR_LOCKED, floor.terrainAt(vault.doorways().get(0)));
        assertEquals(Terrain.SECRET_DOOR, floor.terrainAt(hidden.doorways().get(0)));
    }

    @Test
    void paintsShrineAndChasmRiftInOrdinaryRoom() {
        Floor shrineFloor = new Floor(24, 12, 2, "Test");
        List<Room> shrineRooms = connectedRooms(shrineFloor);
        new RoomDecorator().decorate(shrineFloor, shrineRooms, Zone.UNDERCROFT,
                new ScriptedRng(scriptWithTail(0, 0, 100, 0, 0, 0)), true);

        Room shrine = shrineRooms.get(1);
        assertEquals(RoomType.SHRINE, shrine.type());
        assertEquals(Terrain.ALTAR, shrineFloor.terrainAt(shrine.center()));
        assertEquals(Terrain.PILLAR, shrineFloor.terrainAt(
                new Position(shrine.left(), shrine.top())));

        Floor riftFloor = new Floor(24, 12, 2, "Test");
        List<Room> riftRooms = connectedRooms(riftFloor);
        new RoomDecorator().decorate(riftFloor, riftRooms, Zone.UNDERCROFT,
                new ScriptedRng(scriptWithTail(0, 0, 95, 0, 0, 0, 0)), true);

        Room rift = riftRooms.get(1);
        assertEquals(RoomType.CHASM_RIFT, rift.type());
        long openTiles = java.util.stream.IntStream.range(rift.top(), rift.bottom() + 1)
                .mapToObj(y -> riftFloor.terrainAt(new Position(rift.left() + rift.width() / 2, y)))
                .filter(terrain -> terrain != Terrain.CHASM)
                .count();
        assertEquals(1L, openTiles);
    }

    private static void assertPainted(RoomType expected, int roll, Terrain decoration) {
        Floor floor = new Floor(12, 12, 2, "Test");
        Room room = new Room(0, 3, 3, 5, 5);
        room.interior().forEach(p -> floor.setTerrain(p, Terrain.FLOOR));
        ScriptedRng rng = new ScriptedRng(script(roll));

        new RoomDecorator().decorate(floor, List.of(room), Zone.UNDERCROFT, rng, false);

        assertEquals(expected, room.type());
        assertEquals(Terrain.STAIRS_UP, floor.terrainAt(floor.entrance()));
        assertTrue(room.interior().stream().map(floor::terrainAt)
                .anyMatch(terrain -> terrain == decoration));
    }

    private static List<Room> connectedRooms(Floor floor) {
        List<Room> rooms = List.of(
                new Room(0, 2, 3, 5, 5),
                new Room(1, 8, 3, 6, 5),
                new Room(2, 17, 3, 5, 5));
        for (Room room : rooms) {
            room.interior().forEach(p -> floor.setTerrain(p, Terrain.FLOOR));
            floor.addRoom(room);
        }
        for (int x : List.of(7, 14, 15, 16)) {
            floor.setTerrain(new Position(x, 5), Terrain.FLOOR);
        }
        return rooms;
    }

    private static void setDeadEnd(Room room, Floor floor) {
        Position door = new Position(room.right() + 1, room.center().y());
        room.addDoorway(door);
        room.setOpenings(1);
        floor.setTerrain(door, Terrain.DOOR_OPEN);
    }

    private static int[] script(int typeRoll) {
        int[] values = new int[40];
        Arrays.fill(values, 0);
        values[1] = typeRoll;
        return values;
    }

    private static int[] scriptWithTail(int... values) {
        int[] script = new int[values.length + 100];
        System.arraycopy(values, 0, script, 0, values.length);
        return script;
    }
}
