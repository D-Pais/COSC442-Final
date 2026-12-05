package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class KeyItemTest {

    @Test
    void floorKeysAndMasterKeyOpenExpectedFloors() {
        KeyItem key = new KeyItem(3);
        assertFalse(key.isMaster());
        assertTrue(key.opens(3));
        assertFalse(key.opens(4));
        assertTrue(new KeyItem(KeyItem.MASTER).isMaster());
    }
}
