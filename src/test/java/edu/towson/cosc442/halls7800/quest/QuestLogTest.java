package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void questLogTracksMutantsVaultsAndQuestItems() {
        QuestLog log = new QuestLog();
        log.onMonsterKilled(edu.towson.cosc442.halls7800.entity.MonsterType.MUTANT);
        log.onVaultUnlocked();
        assertEquals(0, log.mutantsKilled());
        assertEquals(1, log.vaultsUnlocked());
        Inventory pack = new Inventory(5);
        pack.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        assertEquals(1, QuestLog.countQuestItems(pack, QuestItem.Kind.DIPLOMA));
        assertTrue(log.started().isEmpty());
    }

    @Test
    void questFlagsAndMutationProgressAreTrackedOnceOpen() {
        QuestLog log = new QuestLog();
        log.get(Quest.Id.MUTATION_TRIAL).start();
        log.onMonsterKilled(MonsterType.MUTANT);
        log.onMonsterKilled(MonsterType.GIANT_RAT);
        log.onVaultUnlocked();
        log.markMutantsReleased();
        log.markTigerBlessingUsed();

        assertEquals(1, log.mutantsKilled());
        assertEquals(1, log.vaultsUnlocked());
        assertTrue(log.mutantsReleased());
        assertTrue(log.tigerBlessingUsed());
        assertFalse(log.started().isEmpty());
    }
}
