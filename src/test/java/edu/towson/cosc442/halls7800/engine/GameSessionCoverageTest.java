package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class GameSessionCoverageTest {

    private static GameSession session() {
        return new GameSession(71L, new FixedFloorSource()
                .add("One", "#######", "#@....#", "#.....#", "#######")
                .add("Two", "#######", "#.....#", "#....<#", "#######"), "Ada");
    }

    @Test
    void moveCreatureCollectsGoldReportsEventsAndChangesPosition() {
        GameSession game = session();
        Position destination = new Position(2, 1);
        game.placeItem(destination, new Gold(25));
        game.moveCreature(game.player(), destination);

        assertEquals(destination, game.player().position());
        assertEquals(25, game.player().gold());
        assertEquals(25, game.stats().goldCollected());
        assertTrue(game.itemsAt(destination).isEmpty());
    }

    @Test
    void shopAndPerkCommandsRespectCurrentState() {
        GameSession game = session();
        assertEquals("The shop is closed.", game.buy(0));
        assertEquals("The shop is closed.", game.sell(0));
        assertFalse(game.choosePerk(edu.towson.cosc442.halls7800.progression.Perk.TOUGHNESS));
        game.openShop();
        assertTrue(game.isShopOpen());
        assertTrue(game.buy(0).length() > 0);
        game.closeShop();
        assertFalse(game.isShopOpen());
    }

    @Test
    void companionCanRecruitRestAndReturnToAtrium() {
        GameSession game = session();
        assertTrue(game.recruitCompanion());
        assertTrue(game.companion() != null);
        assertFalse(game.recruitCompanion());

        game.companionKnockedOut();
        assertTrue(game.isCompanionResting());
        assertTrue(game.companion() == null);
        game.changeFloor(1);
        game.changeFloor(0);
        assertFalse(game.isCompanionResting());
        assertTrue(game.companion() != null);
    }

    @Test
    void floorVisibilityEndGameAndSightRadiusAreChecked() {
        GameSession game = session();
        game.setSightRadius(2);
        assertEquals(2, game.sightRadius());
        game.refreshVisibility();
        assertTrue(game.currentFloor().isVisible(game.player().position()));
        assertThrows(IllegalArgumentException.class, () -> game.setSightRadius(-1));

        game.endGame(GamePhase.DEAD, "Test defeat");
        assertEquals(GamePhase.DEAD, game.phase());
        assertFalse(game.submit(new WaitCommand()).performed());
        assertThrows(IllegalArgumentException.class,
                () -> game.endGame(GamePhase.PLAYING, "Invalid"));
    }

    @Test
    void monsterPlacementKillAndBlindStateBehaviorsWork() {
        GameSession game = session();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 1), false);
        game.addMonster(rat);
        assertTrue(game.monsters().contains(rat));

        game.player().applyEffect(EffectType.BLINDED, 5, 0);
        game.refreshVisibility();
        assertTrue(game.currentFloor().isVisible(game.player().position()));
        game.killMonster(rat, game.player());
        assertFalse(game.monsters().contains(rat));
    }
}
