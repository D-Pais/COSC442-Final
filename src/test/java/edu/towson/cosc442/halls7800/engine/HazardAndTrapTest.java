package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class HazardAndTrapTest {

    private static GameSession session() {
        return new GameSession(11L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    @Test
    void trapTriggerBranchesRevealAndRecord() {
        GameSession game = session();
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(1, 2));
        Trap poison = new Trap(Trap.Type.POISON_NEEDLE, true);
        Traps.trigger(game, poison);
        assertFalse(poison.isHidden());
        assertEquals(1, game.stats().trapsTriggered());
        assertTrue(game.player().effects().has(EffectType.POISONED));
    }

    @Test
    void searchFindsHiddenTrapAndRevealsIt() {
        GameSession game = session();
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(0));
        Position trapPosition = game.player().position().step(
                edu.towson.cosc442.halls7800.world.Direction.EAST);
        Trap trap = new Trap(Trap.Type.SPIKE, true);
        game.contents().addTrap(trapPosition, trap);
        int found = Traps.search(game);
        assertTrue(found >= 1);
        assertFalse(trap.isHidden());
    }

    @Test
    void hazardsIgniteAndExpire() {
        GameSession game = session();
        Position grass = new Position(3, 1);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        assertTrue(Hazards.ignite(game, grass));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
        assertFalse(Hazards.ignite(game, grass));
        game.setRng(RandomStream.EFFECTS, new ScriptedRng(99));
        for (int i = 0; i < Hazards.FIRE_DURATION; i++) {
            Hazards.tick(game);
        }
        assertEquals(0, game.contents().fireAt(grass));
    }

    @Test
    void trapdoorCannotSkipAliveGuardian() {
        GameSession game = new GameSession(11L, new FixedFloorSource()
                .add("Guardian", "########", "#@.....#", "#......#", "########")
                .add("Below", "########", "#<.....#", "#......#", "########")
                .add("BelowTwo", "########", "#......#", "#......#", "########")
                .add("BelowThree", "########", "#......#", "#......#", "########")
                .add("BelowFour", "########", "#......#", "#......#", "########")
                .add("BelowFive", "########", "#......#", "#......#", "########")
                .add("BelowSix", "########", "#......#", "#......#", "########")
                .add("BelowSeven", "########", "#......#", "#......#", "########")
                .add("BelowEight", "########", "#......#", "#......#", "########")
                .add("Sanctum", "########", "#......#", "#......#", "########"), "Ada");
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA,
                new Position(3, 1), false);
        game.addMonster(hydra);

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(0, game.depth());
        assertTrue(game.monsters().contains(hydra));
        assertTrue(game.player().isAlive());
    }
}
