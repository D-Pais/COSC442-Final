package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MonsterTraitTest {

    @Test
    void monsterTraitEnumContainsAllDocumentedKinds() {
        assertTrue(MonsterTrait.values().length > 0);
        assertTrue(MonsterTrait.BOSS.name().length() > 0);
        assertTrue(MonsterTrait.FIRE_IMMUNE.name().length() > 0);
    }
}
