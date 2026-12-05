package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class DropCommandTest {

    @Test
    void dropsItemAndRejectsMissingSlot() {
        GameSession game = new GameSession(102L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertTrue(game.submit(new DropCommand(slot)).performed());
        assertTrue(game.itemsAt(game.player().position()).contains(potion));
        assertFalse(game.submit(new DropCommand(100)).performed());
    }

    private static GameSession shrineGame() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "########", "#@..__.#", "########")
                .add("Undercroft", "#######", "#@_.>.#", "#######")
                .add("Next", "#######", "#@....#", "#######");
        return new GameSession(102L, source, "Ada");
    }

    @Test
    void shrineIdentifiesPotionAndUpdatesKindKnowledge() {
        GameSession game = shrineGame();
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);

        edu.towson.cosc442.halls7800.engine.CommandResult result =
                game.submit(new DropCommand(slot));

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(2, game.shrineChargesAt(game.player().position()));
        assertTrue(result.message().contains("reveals"));
    }

    @Test
    void shrineIdentifiesScrollKindForQuestProgress() {
        GameSession game = shrineGame();
        game.quests().get(edu.towson.cosc442.halls7800.quest.Quest.Id.TRANSLATION).start();
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);
        int slot = game.player().inventory().indexOf(scroll);

        game.submit(new DropCommand(slot));

        assertTrue(game.identification().isKnown(Scroll.Kind.DOCUMENTATION));
        assertEquals(2, game.shrineChargesAt(game.player().position()));
        assertEquals(1, game.quests().get(edu.towson.cosc442.halls7800.quest.Quest.Id.TRANSLATION).progress());
    }

    @Test
    void unidentifiedCursedWeaponIsIdentifiedBeforeLaterCurseCanBeLifted() {
        GameSession game = shrineGame();
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -3, false);
        game.player().inventory().add(weapon);

        edu.towson.cosc442.halls7800.engine.CommandResult first =
                game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        assertTrue(weapon.isKnown());
        assertTrue(weapon.isCursed());
        assertEquals(2, game.shrineChargesAt(game.player().position()));
        assertTrue(first.message().contains("cursed"));

        game.player().inventory().add(weapon);
        edu.towson.cosc442.halls7800.engine.CommandResult second =
                game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        assertFalse(weapon.isCursed());
        assertEquals(0, weapon.upgrade());
        assertEquals(0, game.shrineChargesAt(game.player().position()));
        assertTrue(second.message().contains("lifts the curse"));
    }

    @Test
    void oneChargeDoesNotLiftAKnownCurse() {
        GameSession game = shrineGame();
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));

        Potion first = new Potion(Potion.Kind.POISON, 1);
        Potion second = new Potion(Potion.Kind.BLINDNESS, 1);
        game.player().inventory().add(first);
        game.submit(new DropCommand(game.player().inventory().indexOf(first)));
        game.player().inventory().add(second);
        game.submit(new DropCommand(game.player().inventory().indexOf(second)));
        assertEquals(1, game.shrineChargesAt(game.player().position()));

        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -1, true);
        game.player().inventory().add(weapon);
        edu.towson.cosc442.halls7800.engine.CommandResult result =
                game.submit(new DropCommand(game.player().inventory().indexOf(weapon)));

        assertTrue(weapon.isCursed());
        assertEquals(1, game.shrineChargesAt(game.player().position()));
        assertFalse(result.message().contains("lifts the curse"));
    }

    @Test
    void shrineChargesStayPerAltarAndSurviveLeavingTheFloor() {
        GameSession game = shrineGame();
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);
        game.submit(new DropCommand(game.player().inventory().indexOf(potion)));
        assertEquals(2, game.shrineChargesAt(game.player().position()));

        game.changeFloor(2);
        game.changeFloor(1);
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.WEST));
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.WEST));
        assertEquals(2, game.shrineChargesAt(game.player().position()));
    }

    @Test
    void atriumAltarIsDormantAndUsesNoCharge() {
        GameSession game = shrineGame();
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        game.submit(new edu.towson.cosc442.halls7800.engine.MoveCommand(Direction.EAST));
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(potion);

        game.submit(new DropCommand(game.player().inventory().indexOf(potion)));

        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(0, game.shrineChargesAt(game.player().position()));
    }
}
