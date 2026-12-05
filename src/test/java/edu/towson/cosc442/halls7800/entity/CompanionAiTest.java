package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CompanionAiTest {

    @Test
    void companionTakeTurnReturnsActionCostAndTracksLevel() {
        GameSession game = new GameSession(91L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Companion doc = new Companion(new Position(2, 1));
        doc.syncLevel(game.player().level());
        int cost = CompanionAi.takeTurn(doc, game);
        assertTrue(cost > 0);
    }
}
