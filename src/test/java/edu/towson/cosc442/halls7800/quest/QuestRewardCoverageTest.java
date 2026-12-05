package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class QuestRewardCoverageTest {

    private static GameSession session() {
        return new GameSession(82L, new FixedFloorSource()
                .add("Hub", "########", "#@.....#", "#......#", "########"), "Ada");
    }

    @Test
    void archivistStartsThenReportsRequirementsProgress() {
        GameSession game = session();
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(2, 1));
        String first = Conversations.talk(game, archivist);
        assertTrue(first.contains("requirements"));
        String second = Conversations.talk(game, archivist);
        assertTrue(second.contains("requirements"));
    }

    @Test
    void archivistCompletesRequirementsAndAwardsReward() {
        GameSession game = session();
        Quest quest = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        quest.start();
        quest.setProgress(3);
        String text = Conversations.talk(game,
                new Npc(Npc.Role.ARCHIVIST, new Position(2, 1)));
        assertTrue(text.contains("All three"));
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertTrue(game.player().gold() >= 100);
    }

    @Test
    void otherNpcConversationsStartOrReportQuests() {
        GameSession game = session();
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.TINKERER, new Position(2, 1))).contains("Conover"));
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.LOREMASTER, new Position(2, 1))).contains("Loremaster"));
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.SCRIBE, new Position(2, 1))).contains("Scribe"));
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.LOCKSMITH, new Position(2, 1))).contains("Locksmith"));
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.WARDEN, new Position(2, 1))).contains("Warden"));
    }
}
