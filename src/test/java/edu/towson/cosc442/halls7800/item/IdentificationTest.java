package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class IdentificationTest {

    @Test
    void identifiesPotionsScrollsAndEquippables() {
        Identification id = new Identification(new SplitMixRng(55L));
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 1, false);
        assertFalse(id.isIdentified(potion));
        id.identify(potion);
        assertTrue(id.isKnown(Potion.Kind.HEALING));
        id.identify(scroll);
        assertTrue(id.isKnown(Scroll.Kind.DOCUMENTATION));
        id.identify(weapon);
        assertTrue(weapon.isKnown());
    }
}
