package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.gen.ProceduralFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.persist.ReplayRunner;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    private static GameSession hubSession(String name, Difficulty difficulty) {
        return new GameSession(104L, new FixedFloorSource()
                .add("Atrium", "#####", "#<..#", "#####"), name, difficulty);
    }

    @Test
    void encodesAndRejectsWrongStairDirection() {
        GameSession game = new GameSession(104L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        assertEquals("S:D", StairsCommand.descend().encode());
        assertEquals("S:U", StairsCommand.ascend().encode());
        assertTrue(StairsCommand.descend().isDown());
        assertFalse(StairsCommand.ascend().isDown());
        assertFalse(game.submit(StairsCommand.descend()).performed());
        assertFalse(game.submit(StairsCommand.ascend()).performed());
        for (int i = 0; i < 5; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("Ada", game.player().name());
        assertEquals(Difficulty.UNDERGRADUATE, game.difficulty());
    }

    @Test
    void fifthAttemptsEscalateNameAndDifficultyAndFlunkieDiesOnTheirFifth() {
        GameSession game = hubSession("Ada", Difficulty.FRESHMAN);
        int originalMaxHp = game.player().maxHp();

        assertFalse(game.submit(StairsCommand.ascend()).performed());
        assertEquals("You will not leave the Halls without the Diploma.", game.messages().lastText());
        for (int i = 1; i < 5; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("Ada The Dropout", game.player().name());
        assertEquals(Difficulty.UNDERGRADUATE, game.difficulty());
        assertEquals(originalMaxHp, game.player().maxHp());
        assertTrue(game.messages().lastText().contains("The Halls have become Undergraduate difficulty."));

        for (int i = 0; i < 5; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("Ada The Flunkie", game.player().name());
        assertEquals(Difficulty.GRADUATE, game.difficulty());
        assertTrue(game.messages().lastText().contains("The Halls have become Graduate difficulty."));

        for (int i = 0; i < 4; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
            assertEquals(GamePhase.PLAYING, game.phase());
        }
        assertFalse(game.submit(StairsCommand.ascend()).performed());
        assertEquals(GamePhase.DEAD, game.phase());
        assertEquals("flunked out of Towson University", game.stats().causeOfDeath());
        assertTrue(game.messages().lastText().contains("You flunked out of Towson University."));
        assertEquals(originalMaxHp, game.player().maxHp());
    }

    @Test
    void suffixChecksIgnoreCaseAndDiplomaStillAllowsLeaving() {
        GameSession dropout = hubSession("Ada tHe DrOpOuT", Difficulty.UNDERGRADUATE);
        for (int i = 0; i < 5; i++) {
            assertFalse(dropout.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("Ada The Flunkie", dropout.player().name());
        assertEquals(Difficulty.GRADUATE, dropout.difficulty());

        GameSession exactDropout = hubSession("The Dropout", Difficulty.UNDERGRADUATE);
        for (int i = 0; i < 5; i++) {
            assertFalse(exactDropout.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("The Flunkie", exactDropout.player().name());

        GameSession capped = hubSession("Ada", Difficulty.GRADUATE);
        for (int i = 0; i < 5; i++) {
            assertFalse(capped.submit(StairsCommand.ascend()).performed());
        }
        assertEquals("Ada The Dropout", capped.player().name());
        assertEquals(Difficulty.GRADUATE, capped.difficulty());
        assertTrue(capped.messages().lastText().contains("The Halls cannot grow more difficult."));

        GameSession flunkie = hubSession("Ada tHe FlUnKiE", Difficulty.UNDERGRADUATE);
        for (int i = 0; i < 4; i++) {
            assertFalse(flunkie.submit(StairsCommand.ascend()).performed());
            assertEquals(GamePhase.PLAYING, flunkie.phase());
        }
        assertFalse(flunkie.submit(StairsCommand.ascend()).performed());
        assertEquals(GamePhase.DEAD, flunkie.phase());
        assertEquals(Difficulty.UNDERGRADUATE, flunkie.difficulty());

        GameSession graduate = hubSession("Ada", Difficulty.UNDERGRADUATE);
        for (int i = 0; i < 4; i++) {
            assertFalse(graduate.submit(StairsCommand.ascend()).performed());
        }
        graduate.player().inventory().add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        assertTrue(graduate.submit(StairsCommand.ascend()).performed());
        assertEquals(GamePhase.VICTORY, graduate.phase());
        assertEquals("Ada", graduate.player().name());
        assertEquals(Difficulty.UNDERGRADUATE, graduate.difficulty());
    }

    @Test
    void escalationChangesOnlyFutureFloorsAndPreservesPlayerAndVisitedFloorState() {
        long seed = 43L;
        ProceduralFloorSource source = new ProceduralFloorSource(seed, Difficulty.UNDERGRADUATE);
        GameSession game = new GameSession(seed, source, "Ada", Difficulty.UNDERGRADUATE);
        game.changeFloor(1);
        Floor visitedFloor = game.floor();
        FloorContents visitedContents = game.contents();
        List<Integer> monsterHp = visitedContents.monsters().stream().map(monster -> monster.hp()).toList();
        Map<Position, List<Item>> items = new HashMap<>();
        visitedContents.piles().forEach((position, pile) -> items.put(position, List.copyOf(pile)));
        int playerHp = game.player().hp();
        int playerMaxHp = game.player().maxHp();
        int playerLevel = game.player().level();
        int playerExperience = game.player().experience();

        game.changeFloor(0);
        game.player().setPosition(game.floor().positionsOf(Terrain.STAIRS_UP).get(0));
        for (int i = 0; i < 5; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
        }
        assertEquals(Difficulty.GRADUATE, game.difficulty());
        assertEquals(playerHp, game.player().hp());
        assertEquals(playerMaxHp, game.player().maxHp());
        assertEquals(playerLevel, game.player().level());
        assertEquals(playerExperience, game.player().experience());
        assertSame(visitedFloor, game.visitedFloor(1));
        assertEquals(monsterHp, visitedContents.monsters().stream().map(monster -> monster.hp()).toList());
        assertEquals(items, visitedContents.piles());

        ProceduralFloorSource control = new ProceduralFloorSource(seed, Difficulty.UNDERGRADUATE);
        int undergraduateMonsterCount = control.populate(control.createFloor(2)).monsters().size();
        game.changeFloor(1);
        assertSame(visitedFloor, game.floor());
        assertSame(visitedContents, game.contents());
        game.changeFloor(2);
        assertTrue(game.contents().monsters().size() > undergraduateMonsterCount);
    }

    @Test
    void replayUsesStartingNameAndDifficultyToReproduceTheEasterEgg() {
        GameSession game = GameFactory.newGame(42L, "Ada", Difficulty.FRESHMAN);
        moveToUpStair(game);
        for (int i = 0; i < 10; i++) {
            assertFalse(game.submit(StairsCommand.ascend()).performed());
        }

        RunRecord record = RunRecord.of(game);
        assertEquals("Ada", record.playerName());
        assertEquals(Difficulty.FRESHMAN, record.difficulty());

        GameSession replay = ReplayRunner.replay(record);
        assertEquals("Ada The Flunkie", replay.player().name());
        assertEquals(Difficulty.GRADUATE, replay.difficulty());
        assertEquals(game.recording(), replay.recording());
    }

    private static void moveToUpStair(GameSession game) {
        Floor floor = game.floor();
        Position start = game.player().position();
        Position goal = floor.positionsOf(Terrain.STAIRS_UP).get(0);
        Map<Position, Position> previous = new HashMap<>();
        Map<Position, Direction> directions = new HashMap<>();
        ArrayDeque<Position> pending = new ArrayDeque<>();
        previous.put(start, start);
        pending.add(start);

        while (!pending.isEmpty() && !previous.containsKey(goal)) {
            Position from = pending.remove();
            for (Direction direction : Direction.CARDINALS) {
                Position to = from.step(direction);
                if (!previous.containsKey(to) && !game.isOccupied(to) && floor.canStep(from, direction, false)) {
                    previous.put(to, from);
                    directions.put(to, direction);
                    pending.add(to);
                }
            }
        }
        assertTrue(previous.containsKey(goal));

        List<Direction> path = new ArrayList<>();
        for (Position at = goal; !at.equals(start); at = previous.get(at)) {
            path.add(directions.get(at));
        }
        Collections.reverse(path);
        for (Direction direction : path) {
            assertTrue(game.submit(new MoveCommand(direction)).performed());
        }
    }
}
