package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    @Test
    void allNpcRolesProduceConversationText() {
        GameSession game = new GameSession(112L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        for (Npc.Role role : Npc.Role.values()) {
            String text = Conversations.talk(game,
                    new Npc(role, new Position(1, 1), "A sign"));
            assertTrue(text.length() > 0);
        }
    }
}
