package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Wand;
import org.junit.jupiter.api.Test;

class CommandCoverageTest {

    private static GameSession session() {
        return new GameSession(31L, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#.....#", "#######"), "Ada");
    }

    @Test
    void throwRejectsMissingAndWrongItems() {
        GameSession game = session();
        assertFalse(game.submit(new ThrowCommand(0)).performed());
        game.player().inventory().add(new Potion(Potion.Kind.HEALING, 1));
        assertFalse(game.submit(new ThrowCommand(game.player().inventory().size() - 1)).performed());
    }

    @Test
    void throwWithMissileRejectsNoTarget() {
        GameSession game = session();
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 3);
        game.player().inventory().add(darts);
        assertFalse(game.submit(new ThrowCommand(game.player().inventory().size() - 1)).performed());
    }

    @Test
    void wandRejectsNoTargetAndMissingSlots() {
        GameSession game = session();
        assertFalse(game.submit(new UseItemCommand(100)).performed());
        game.player().inventory().add(new Wand(Wand.Kind.FIREBOLT, 3));
        int slot = game.player().inventory().size() - 1;
        assertFalse(game.submit(new UseItemCommand(slot)).performed());
    }

    @Test
    void potionUseCanHealAndIdentify() {
        GameSession game = session();
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().size() - 1;
        CommandResult result = game.submit(new UseItemCommand(slot));
        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HEALING));
        assertTrue(result.message().contains("potion") || result.message().contains("better"));
    }
}
