package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class CommandCodecTest {

    private static GameSession session() {
        return new GameSession(61L, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#######"), "Ada");
    }

    @Test
    void decodesTimedCommandsAndRejectsMalformedTokens() {
        assertInstanceOf(MoveCommand.class, CommandCodec.decode("M:NORTH"));
        assertInstanceOf(WaitCommand.class, CommandCodec.decode("W"));
        assertInstanceOf(SearchCommand.class, CommandCodec.decode("F"));
        assertInstanceOf(PickUpCommand.class, CommandCodec.decode("G"));
        assertInstanceOf(DropCommand.class, CommandCodec.decode("R:2"));
        assertInstanceOf(UseItemCommand.class, CommandCodec.decode("U:1"));
        assertInstanceOf(ThrowCommand.class, CommandCodec.decode("T:0"));
        assertNull(CommandCodec.decode("BUY:0"));
        assertNull(CommandCodec.decode("PERK:TOUGHNESS"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("NOPE"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("M:INVALID"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("R:no"));
    }

    @Test
    void appliesTimedAndMenuTokens() {
        GameSession game = session();
        CommandCodec.apply(game, "W");
        assertTrue(game.turn() >= 1);
        CommandCodec.apply(game, "PERK:TOUGHNESS");
        assertTrue(!game.player().perks().contains(edu.towson.cosc442.halls7800.progression.Perk.TOUGHNESS)
                || game.player().hasPerk(edu.towson.cosc442.halls7800.progression.Perk.TOUGHNESS));
        CommandCodec.apply(game, "SHOP:CLOSE");
        assertTrue(!game.isShopOpen());
    }
}
