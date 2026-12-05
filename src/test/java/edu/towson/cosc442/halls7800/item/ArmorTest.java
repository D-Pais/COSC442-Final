package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ArmorTest {

    @Test
    void armorCalculatesValueAndName() {
        Armor armor = new Armor(Armor.Kind.TU_HOODIE, 1, true);
        assertEquals(Armor.Kind.TU_HOODIE, armor.kind());
        assertEquals(armor.kind().armor() + armor.upgrade(), armor.armorValue());
        assertEquals(armor.kind().evasionPenalty(), armor.evasionPenalty());
        assertTrue(armor.value() > 0);
        assertTrue(armor.name(new Identification(new SplitMixRng(1L))).contains("+1"));
    }
}
