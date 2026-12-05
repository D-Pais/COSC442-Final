package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class NpcTest {

    @Test
    void npcRoleTextAndPersonGrammarWork() {
        Npc npc = new Npc(Npc.Role.ARCHIVIST, new Position(2, 2), "Notice");
        assertEquals(Npc.Role.ARCHIVIST, npc.role());
        assertEquals("Notice", npc.text());
        assertTrue(npc.subject().contains("Archivist"));
        assertEquals(0, npc.takeDamage(100));
    }
}
