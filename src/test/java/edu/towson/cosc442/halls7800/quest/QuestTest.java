package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void questLifecycleProgressAndCompletionWork() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertFalse(quest.isOpen());
        quest.start();
        quest.setProgress(-10);
        assertEquals(0, quest.progress());
        quest.setProgress(99);
        assertEquals(3, quest.progress());
        assertEquals(Quest.State.READY, quest.state());
        assertTrue(quest.isOpen());
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertFalse(quest.isOpen());
    }

    @Test
    void readyQuestCanReturnToActiveAndNotStartedCannotProgress() {
        Quest quest = new Quest(Quest.Id.TRANSLATION);
        quest.setProgress(5);
        assertEquals(Quest.State.NOT_STARTED, quest.state());
        quest.start();
        quest.setProgress(5);
        assertEquals(Quest.State.READY, quest.state());
        quest.setProgress(2);
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertThrows(IllegalStateException.class, quest::complete);
    }

    @Test
    void questIdsAndQuestLogTrackFlagsAndItems() {
        QuestLog log = new QuestLog();
        assertEquals(Quest.State.NOT_STARTED, log.state(Quest.Id.DIPLOMA));
        log.get(Quest.Id.DIPLOMA).start();
        assertTrue(log.started().contains(log.get(Quest.Id.DIPLOMA)));

        Inventory pack = new Inventory(5);
        pack.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        assertEquals(1, QuestLog.countQuestItems(pack, QuestItem.Kind.DIPLOMA));

        log.onVaultUnlocked();
        log.onVaultUnlocked();
        assertEquals(2, log.vaultsUnlocked());
        log.markMutantsReleased();
        log.markTigerBlessingUsed();
        assertTrue(log.mutantsReleased());
        assertTrue(log.tigerBlessingUsed());
    }

    @Test
    void requirementsQuestCountsItemsInsteadOfStackSlots() {
        Inventory pack = new Inventory(5);
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));

        assertEquals(3, QuestLog.countQuestItems(
                pack, QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void questMetadataAndShopPricesAreAvailable() {
        assertEquals("The Diploma of Ascendance", Quest.Id.DIPLOMA.title());
        assertEquals("Archivist Dehlinger", Quest.Id.DIPLOMA.giver());
        assertEquals(3, Quest.Id.LOST_REQUIREMENTS.goal());
        assertEquals(1, Shop.buyPrice(new edu.towson.cosc442.halls7800.item.Gold(1)));
        assertEquals(0, Shop.sellPrice(new edu.towson.cosc442.halls7800.item.Gold(1)));
    }
}
