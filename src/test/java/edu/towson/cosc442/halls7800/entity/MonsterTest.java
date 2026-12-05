package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterTest {

    @Test
    void monsterStateTargetsFearAndGenerationWork() {
        Monster monster = new Monster(MonsterType.OFF_BY_ONE_GOBLIN,
                new Position(3, 3), true);
        assertTrue(monster.isAsleep());
        assertEquals(Monster.State.SLEEPING, monster.state());
        monster.alert();
        assertEquals(Monster.State.HUNTING, monster.state());

        monster.setLastKnownPlayerPosition(new Position(1, 1));
        monster.setWanderTarget(new Position(2, 2));
        assertEquals(new Position(1, 1), monster.lastKnownPlayerPosition());
        assertEquals(new Position(2, 2), monster.wanderTarget());

        monster.frighten(4);
        assertEquals(Monster.State.FLEEING, monster.state());
        assertEquals(4, monster.fearTurns());
        monster.countDownFear();
        assertEquals(3, monster.fearTurns());
        monster.countFleeingTurn();
        assertEquals(1, monster.turnsFleeing());
        monster.incrementGeneration();
        assertEquals(1, monster.generation());
        monster.setStolenGold(25);
        assertEquals(25, monster.stolenGold());
        monster.advanceBossPhase();
        assertEquals(1, monster.bossPhase());
    }

    @Test
    void monsterImmunityAndBossFlagsDependOnType() {
        Monster fire = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), false);
        assertFalse(fire.isImmuneTo(DamageType.FIRE));
        Monster boss = new Monster(MonsterType.HOLLOW_REGISTRAR, new Position(1, 1), false);
        assertTrue(boss.isBoss());
        assertTrue(boss.meleeAttack().maxDamage() >= 1);
    }
}
