package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CompanionTest {

    @Test
    void companionLevelKillsAndAttackScale() {
        Companion doc = new Companion(new Position(1, 1));
        doc.syncLevel(5);
        assertEquals(5, doc.level());
        assertTrue(doc.accuracy() >= 8);
        assertTrue(doc.meleeAttack().maxDamage() >= 5);
        doc.recordKill();
        assertEquals(1, doc.kills());
    }
}
