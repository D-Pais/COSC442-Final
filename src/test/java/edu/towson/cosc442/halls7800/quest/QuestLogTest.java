package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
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
}
