package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ConversationTest {

    @Test
    void npcConversationsReturnText() {
        GameSession game = new GameSession(13L, new FixedFloorSource()
                .add("Hub", "####", "#@>#", "####"), "Ada");
        for (Npc.Role role : Npc.Role.values()) {
            Npc npc = new Npc(role, new Position(1, 1), "Notice text");
            String text = Conversations.talk(game, npc);
            assertNotNull(text);
        }
    }

    @Test
    void questGiversProgressWhenStarted() {
        GameSession game = new GameSession(14L, new FixedFloorSource()
                .add("Hub", "####", "#@>#", "####"), "Ada");
        String archivist = Conversations.talk(game,
                new Npc(Npc.Role.ARCHIVIST, new Position(1, 1)));
        assertTrue(archivist.contains("Archivist"));
        String loremaster = Conversations.talk(game,
                new Npc(Npc.Role.LOREMASTER, new Position(1, 1)));
        assertTrue(loremaster.contains("Loremaster"));
    }
}
