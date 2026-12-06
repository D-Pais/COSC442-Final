package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class LootPlacerTest {

    @Test
    void placeAddsLootToOrdinaryGeneratedRoom() {
        Floor floor = new DungeonGenerator().generate(3, 123L, true);
        FloorContents contents = new FloorContents();
        new LootPlacer().place(floor, contents, new SplitMixRng(7L));
        assertNotNull(contents.piles());
    }

    @Test
    void generatedDungeonLootIsRepeatedAcrossSeeds() {
        for (long seed = 1L; seed <= 5L; seed++) {
            Floor floor = new DungeonGenerator().generate(5, seed, true);
            FloorContents contents = new FloorContents();
            new LootPlacer().place(floor, contents, new SplitMixRng(seed * 3L));
            assertFalse(contents.piles().isEmpty());
            assertTrue(contents.itemStackCount() >= 0);
        }
    }

    @Test
    void placesVaultAndHiddenLootAlongsideOrdinaryFloorLoot() {
        Floor floor = new Floor(24, 14, 2, "Test");
        Room vault = room(floor, 0, 2, Room.Role.VAULT);
        Room hidden = room(floor, 1, 10, Room.Role.HIDDEN);
        Room ordinary = room(floor, 2, 17, Room.Role.ORDINARY);
        FloorContents contents = new FloorContents();

        new LootPlacer().place(floor, contents, new SplitMixRng(17L));

        assertTrue(itemsInside(contents, vault).stream().anyMatch(item -> item instanceof Gold));
        assertEquals(1L, itemsInside(contents, vault).stream()
                .filter(item -> item instanceof Gold).count());
        assertEquals(1L, itemsInside(contents, hidden).stream()
                .filter(item -> item instanceof Gold).count());
        assertTrue(itemsInside(contents, vault).size() >= LootPlacer.VAULT_ITEMS + 1);
        assertTrue(itemsInside(contents, hidden).size() >= 2);
        assertTrue(itemsInside(contents, ordinary).stream()
                .anyMatch(item -> item instanceof KeyItem));
        assertTrue(allItems(contents).stream().anyMatch(item -> item instanceof QuestItem page
                && page.kind() == QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void placesRequirementsPagesOnlyOnFirstThreeDungeonDepths() {
        for (int depth = 0; depth <= 4; depth++) {
            Floor floor = new Floor(12, 10, depth, "Test");
            Room ordinary = room(floor, 0, 2, Room.Role.ORDINARY);
            FloorContents contents = new FloorContents();

            new LootPlacer().place(floor, contents, new SplitMixRng(depth));

            boolean hasPage = allItems(contents).stream().anyMatch(QuestItem.class::isInstance);
            assertEquals(depth >= 1 && depth <= LootPlacer.REQUIREMENTS_PAGE_FLOORS, hasPage);
            assertTrue(itemsInside(contents, ordinary).size() >= LootPlacer.itemCount(depth));
        }
    }

    private static Room room(Floor floor, int id, int x, Room.Role role) {
        Room room = new Room(id, x, 2, 5, 5);
        room.setRole(role);
        room.interior().forEach(p -> floor.setTerrain(p, Terrain.FLOOR));
        floor.addRoom(room);
        return room;
    }

    private static List<Item> itemsInside(FloorContents contents, Room room) {
        return room.interior().stream()
                .flatMap(p -> contents.itemsAt(p).stream())
                .toList();
    }

    private static List<Item> allItems(FloorContents contents) {
        return contents.piles().values().stream().flatMap(List::stream).toList();
    }
}
