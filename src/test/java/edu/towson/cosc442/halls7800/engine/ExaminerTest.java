package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    @Test
    void examinerDescribesPlayerUnseenAndVisibleTiles() {
        GameSession game = new GameSession(21L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Position here = game.player().position();
        assertTrue(Examiner.describe(game, here).contains("That's you"));
        assertTrue(Examiner.describe(game, new Position(99, 99)).contains("haven't"));
    }

    @Test
    void examinerDescribesMonsterNpcAndTrap() {
        GameSession game = new GameSession(22L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Position p = new Position(3, 1);
        Monster monster = new Monster(MonsterType.GIANT_RAT, p, false);
        game.addMonster(monster);
        game.refreshVisibility();
        String text = Examiner.describe(game, p);
        assertTrue(text.contains("rat") || text.contains("Giant"));

        Npc npc = new Npc(Npc.Role.ARCHIVIST, new Position(4, 1));
        game.contents().addNpc(npc);
        game.contents().addTrap(p, new Trap(Trap.Type.SPIKE, false));
        game.refreshVisibility();
        assertTrue(Examiner.describe(game, p).length() > 0);
    }

    @Test
    void describeMonsterIncludesStateAndTraits() {
        Monster boss = new Monster(MonsterType.HOLLOW_REGISTRAR,
                new Position(1, 1), false);
        String description = Examiner.describeMonster(boss);
        assertTrue(description.contains("Registrar"));
        assertTrue(description.contains("HP"));
    }

    @Test
    void examinerReportsShrineChargesAndDormancy() {
        GameSession powered = new GameSession(22L, new FixedFloorSource()
                .add("Atrium", "#######", "#@....#", "#######")
                .add("Shrine", "#######", "#@_...#", "#######"), "Ada");
        powered.changeFloor(1);
        Position shrine = powered.player().position().step(Direction.EAST);
        powered.refreshVisibility();
        assertTrue(Examiner.describe(powered, shrine).contains("3 charges remain"));

        GameSession dormant = new GameSession(23L, new FixedFloorSource()
                .add("Atrium", "#######", "#@_..>#", "#######"), "Ada");
        Position altar = dormant.player().position().step(Direction.EAST);
        dormant.refreshVisibility();
        assertTrue(Examiner.describe(dormant, altar).contains("dormant"));
    }
}
