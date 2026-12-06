package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class WandZapperTest {

    @Test
    void noVisibleTargetRejectsZap() {
        GameSession game = new GameSession(110L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        assertFalse(WandZapper.zap(game, wand).performed());
    }

    @Test
    void wandBoltsApplyEffectsAndConsumeTheirCharges() {
        GameSession throttling = new GameSession(111L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Monster nearest = new Monster(MonsterType.GIANT_RAT,
                new Position(2, 1), true);
        Monster farther = new Monster(MonsterType.GIANT_RAT,
                new Position(4, 1), true);
        throttling.addMonster(nearest);
        throttling.addMonster(farther);
        throttling.refreshVisibility();
        Wand throttleWand = new Wand(Wand.Kind.THROTTLING, 1);

        CommandResult throttled = WandZapper.zap(throttling, throttleWand);

        assertTrue(throttled.performed());
        assertEquals(0, throttleWand.charges());
        assertTrue(nearest.effects().has(EffectType.SLOWED));
        assertFalse(farther.effects().has(EffectType.SLOWED));
        assertEquals(Monster.State.HUNTING, nearest.state());

        CommandResult empty = WandZapper.zap(throttling, throttleWand);
        assertTrue(empty.performed());
        assertTrue(empty.message().contains("no charges"));
        assertEquals(0, throttleWand.charges());

        GameSession interrupting = new GameSession(117L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Monster target = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), true);
        interrupting.addMonster(target);
        interrupting.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0));
        interrupting.refreshVisibility();
        Wand interruptWand = new Wand(Wand.Kind.INTERRUPTS, 1);

        assertTrue(WandZapper.zap(interrupting, interruptWand).performed());
        assertTrue(target.effects().has(EffectType.STUNNED));
        assertTrue(target.hp() < target.maxHp());

        GameSession fire = new GameSession(118L, new FixedFloorSource()
                .add("Room", "########", "#@.....#", "#......#", "########"), "Ada");
        Position grass = new Position(3, 1);
        Monster burning = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), true);
        fire.addMonster(burning);
        fire.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0));
        fire.floor().setTerrain(grass, Terrain.TALL_GRASS);
        fire.refreshVisibility();
        Wand fireWand = new Wand(Wand.Kind.FIREBOLT, 1);

        assertTrue(WandZapper.zap(fire, fireWand).performed());
        assertEquals(Hazards.FIRE_DURATION, fire.contents().fireAt(grass));
        assertTrue(burning.hp() < burning.maxHp());
    }
}
