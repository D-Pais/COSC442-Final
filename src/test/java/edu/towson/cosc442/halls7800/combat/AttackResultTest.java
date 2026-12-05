package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AttackResultTest {

    @Test
    void missFactoryCreatesRejectedAttackResult() {
        AttackResult miss = AttackResult.miss();
        assertFalse(miss.hit());
        assertFalse(miss.critical());
        assertEquals(0, miss.damage());
        assertEquals(0, miss.absorbed());
        assertEquals(false, miss.killed());
    }
}
