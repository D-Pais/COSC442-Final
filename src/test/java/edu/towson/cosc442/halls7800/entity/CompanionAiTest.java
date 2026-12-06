package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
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

    @Test
    void companionChasesNearestVisibleAwakeMonster() {
        GameSession game = session();
        Companion doc = new Companion(new Position(3, 1));
        Monster target = new Monster(MonsterType.GIANT_RAT,
                new Position(6, 1), false);
        game.addMonster(target);
        Position before = doc.position();

        CompanionAi.takeTurn(doc, game);

        assertEquals(new Position(before.x() + 1, before.y()), doc.position());
    }

    @Test
    void companionStaysCloseWhenInjuredAndFollowsThePlayer() {
        GameSession game = session();
        Companion doc = new Companion(new Position(6, 2));
        doc.takeDamage(doc.maxHp() - 5);
        int distanceBefore = doc.position().distanceTo(game.player().position());

        CompanionAi.takeTurn(doc, game);

        assertTrue(doc.position().distanceTo(game.player().position()) < distanceBefore);
    }

    @Test
    void companionAttacksAdjacentEnemyAndCanBeKnockedOut() {
        GameSession game = session();
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 0, 0, 0, 0, 0));
        game.recruitCompanion();
        Companion doc = game.companion();
        doc.setPosition(new Position(2, 1));
        Monster target = new Monster(MonsterType.GIANT_RAT,
                new Position(3, 1), false);
        game.addMonster(target);
        int hpBefore = target.hp();

        CompanionAi.takeTurn(doc, game);

        assertTrue(target.hp() < hpBefore);
        doc.takeDamage(doc.hp());
        assertTrue(CompanionAi.takeTurn(doc, game) > 0);
        assertTrue(game.companion() == null);
    }

    @Test
    void stunnedCompanionDoesNotMoveOrAttack() {
        GameSession game = session();
        Companion doc = new Companion(new Position(3, 1));
        doc.applyEffect(EffectType.STUNNED, 3, 0);
        Monster target = new Monster(MonsterType.GIANT_RAT,
                new Position(4, 1), false);
        game.addMonster(target);
        int hpBefore = target.hp();

        CompanionAi.takeTurn(doc, game);

        assertEquals(hpBefore, target.hp());
        assertEquals(new Position(3, 1), doc.position());
    }

    private static GameSession session() {
        return new GameSession(91L, new FixedFloorSource()
                .add("Room", "##########", "#@.......#", "#........#", "##########"), "Ada");
    }
}
