package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CreatureRoleTest {

    @Test
    void companionLevelCombatAndKillCountsWork() {
        Companion doc = new Companion(new Position(2, 2));
        doc.syncLevel(3);
        assertEquals(3, doc.level());
        assertTrue(doc.accuracy() >= 6);
        assertTrue(doc.meleeAttack().maxDamage() >= 5);
        assertEquals("Doc", doc.subject());
        assertEquals("Doc", doc.object());
        doc.recordKill();
        assertEquals(1, doc.kills());
        doc.syncLevel(1);
        assertEquals(3, doc.level());
    }

    @Test
    void npcRoleGrammarAndDamageBehaviorWork() {
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(4, 4), "Notice");
        assertEquals(Npc.Role.ARCHIVIST, archivist.role());
        assertEquals("Notice", archivist.text());
        assertTrue(archivist.subject().contains("Archivist"));
        assertTrue(archivist.object().contains("Archivist"));
        assertEquals(0, archivist.takeDamage(100));
        assertEquals("gesture at", archivist.meleeAttack().verb());
        assertFalse(archivist.isPlayer());
    }
}
