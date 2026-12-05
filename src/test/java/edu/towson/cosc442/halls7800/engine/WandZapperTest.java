package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Wand;
import org.junit.jupiter.api.Test;

class WandZapperTest {

    @Test
    void noVisibleTargetRejectsZap() {
        GameSession game = new GameSession(110L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        assertFalse(WandZapper.zap(game, wand).performed());
    }
}
