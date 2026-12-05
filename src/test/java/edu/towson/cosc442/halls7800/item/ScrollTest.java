package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ScrollTest {

    @Test
    void scrollMetadataAndStackingWork() {
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 2);
        assertEquals(Scroll.Kind.DOCUMENTATION, scroll.kind());
        assertTrue(scroll.isStackable());
        assertTrue(scroll.canStackWith(new Scroll(Scroll.Kind.DOCUMENTATION, 1)));
        assertTrue(scroll.name(new Identification(new SplitMixRng(1L))).length() > 0);
    }
}
