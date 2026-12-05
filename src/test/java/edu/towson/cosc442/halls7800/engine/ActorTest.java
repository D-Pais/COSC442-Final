package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ActorTest {

    private static final class TestActor extends Actor {
        @Override
        protected int act(GameSession session) {
            return 100;
        }
    }

    @Test
    void actorTurnAndSequenceStateWork() {
        TestActor actor = new TestActor();
        assertTrue(actor.isActive());
        actor.setNextTurn(25L);
        actor.setSequence(3L);
        assertEquals(25L, actor.nextTurn());
        assertEquals(3L, actor.sequence());
    }
}
