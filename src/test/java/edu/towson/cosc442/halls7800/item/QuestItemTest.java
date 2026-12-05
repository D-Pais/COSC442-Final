package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class QuestItemTest {

    @Test
    void questItemsExposeKindAndStackingRules() {
        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3);
        assertEquals(QuestItem.Kind.REQUIREMENTS_PAGE, pages.kind());
        assertTrue(pages.isStackable());
        assertTrue(pages.canStackWith(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1)));
        assertFalse(pages.canStackWith(new QuestItem(QuestItem.Kind.DIPLOMA, 1)));
        assertTrue(pages.name(new Identification(new SplitMixRng(1L))).length() > 0);
    }
}
