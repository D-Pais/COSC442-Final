package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class FloorContentsTest {

    @Test
    void monstersItemsNpcsTrapsAndFiresAreTracked() {
        FloorContents contents = new FloorContents();
        Position p = new Position(2, 2);
        Monster monster = new Monster(MonsterType.GIANT_RAT, p, false);
        Npc npc = new Npc(Npc.Role.ARCHIVIST, new Position(3, 3));
        contents.addMonster(monster);
        contents.addNpc(npc);
        assertEquals(monster, contents.monsterAt(p));
        assertEquals(npc, contents.npcAt(new Position(3, 3)));
        assertTrue(contents.removeMonster(monster));
        assertNull(contents.monsterAt(p));

        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        contents.addItem(p, potion);
        contents.addItem(p, new Potion(Potion.Kind.HEALING, 2));
        assertEquals(3, contents.itemsAt(p).get(0).quantity());
        assertTrue(contents.removeItem(p, contents.itemsAt(p).get(0)));
        assertTrue(contents.itemsAt(p).isEmpty());

        Trap trap = new Trap(Trap.Type.SPIKE, true);
        contents.addTrap(p, trap);
        assertEquals(trap, contents.trapAt(p));
        contents.addFire(p, 4);
        assertEquals(4, contents.fireAt(p));
        assertFalse(contents.fires().isEmpty());
    }

    @Test
    void invalidContentsAreRejected() {
        FloorContents contents = new FloorContents();
        assertThrows(IllegalArgumentException.class,
                () -> contents.addFire(new Position(1, 1), 0));
        assertThrows(NullPointerException.class,
                () -> contents.addMonster(null));
        assertThrows(NullPointerException.class,
                () -> contents.addItem(new Position(1, 1), null));
    }
}
