package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapsTest {

    @Test
    void poisonNeedleTriggersAndRecordsTrap() {
        GameSession game = new GameSession(108L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(1, 1));
        Trap trap = new Trap(Trap.Type.POISON_NEEDLE, true);
        Traps.trigger(game, trap);
        assertFalse(trap.isHidden());
        assertEquals(1, game.stats().trapsTriggered());
        assertTrue(game.player().effects().has(EffectType.POISONED));
    }
}
