package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertFalse;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.quest.Quest;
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

    @Test
    void archivistCompletesRequirementsQuestAndRewardsPages() {
        GameSession game = new GameSession(113L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(1, 1));
        int goldBefore = game.player().gold();
        Conversations.talk(game, archivist);
        game.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));
        game.quests().update(game);
        assertEquals(Quest.State.READY,
                game.quests().state(Quest.Id.LOST_REQUIREMENTS));

        String reward = Conversations.talk(game, archivist);

        assertTrue(reward.contains("100 gold"));
        assertEquals(Quest.State.COMPLETED,
                game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        assertEquals(0, game.player().inventory().ofType(QuestItem.class).stream()
                .filter(item -> item.kind() == QuestItem.Kind.REQUIREMENTS_PAGE)
                .mapToInt(QuestItem::quantity).sum());
        assertEquals(goldBefore + Conversations.REQUIREMENTS_GOLD, game.player().gold());
    }

    @Test
    void tigerBlessingHealsAndRecruitsOnlyOnce() {
        GameSession game = new GameSession(114L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Npc statue = new Npc(Npc.Role.TIGER_STATUE, new Position(1, 1));
        game.player().takeDamage(8);
        Conversations.talk(game, statue);
        var companion = game.companion();

        String repeat = Conversations.talk(game, statue);

        assertEquals(game.player().maxHp(), game.player().hp());
        assertTrue(game.player().effects().has(
                edu.towson.cosc442.halls7800.effect.EffectType.SHIELDED));
        assertSame(companion, game.companion());
        assertTrue(repeat.contains("last visit"));
    }

    @Test
    void scribeChargesForDecipheringUntilTranslationQuestIsComplete() {
        GameSession game = new GameSession(115L, new FixedFloorSource()
                .add("Room", "######", "#@...#", "######"), "Ada");
        Npc scribe = new Npc(Npc.Role.SCRIBE, new Position(1, 1));
        Conversations.talk(game, scribe);
        Potion poison = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(poison);
        game.player().addGold(29);

        String insufficientFunds = Conversations.talk(game, scribe);

        assertTrue(insufficientFunds.contains("30 gold"));
        assertEquals(29, game.player().gold());
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));

        game.player().addGold(1);
        String deciphered = Conversations.talk(game, scribe);
        assertTrue(deciphered.contains("(30 gold)"));
        assertEquals(0, game.player().gold());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));

        for (Scroll.Kind kind : Scroll.Kind.values()) {
            if (game.identification().knownScrolls().size() == 5) {
                break;
            }
            game.identification().learn(kind);
        }
        game.quests().update(game);
        String reward = Conversations.talk(game, scribe);

        assertTrue(reward.contains("50 gold"));
        assertEquals(Quest.State.COMPLETED,
                game.quests().state(Quest.Id.TRANSLATION));
        assertEquals(50, game.player().gold());

        Potion blindness = new Potion(Potion.Kind.BLINDNESS, 1);
        game.player().inventory().add(blindness);
        String freeDeciphering = Conversations.talk(game, scribe);
        assertTrue(freeDeciphering.contains(blindness.describe(game.identification())));
        assertEquals(50, game.player().gold());
        assertTrue(game.identification().isKnown(Potion.Kind.BLINDNESS));
    }

    @Test
    void wardenReleasesMutantsAndRewardsCompletedTrial() {
        GameSession game = new GameSession(116L, new FixedFloorSource()
                .add("Room", "############", "#@.........#", "#..........#", "#..........#", "############"),
                "Ada");
        Npc warden = new Npc(Npc.Role.WARDEN, new Position(6, 2));

        String introduction = Conversations.talk(game, warden);

        assertTrue(introduction.contains("of them"));
        assertTrue(game.quests().mutantsReleased());
        assertEquals(3, game.monsters().size());
        assertTrue(game.monsters().stream()
                .allMatch(monster -> monster.type() == MonsterType.MUTANT));

        for (int i = 0; i < 3; i++) {
            game.quests().onMonsterKilled(MonsterType.MUTANT);
        }
        game.quests().update(game);
        assertEquals(Quest.State.READY,
                game.quests().state(Quest.Id.MUTATION_TRIAL));
        game.player().setWeapon(null);

        String reward = Conversations.talk(game, warden);

        assertTrue(reward.contains("mutation score"));
        assertEquals(Quest.State.COMPLETED,
                game.quests().state(Quest.Id.MUTATION_TRIAL));
        assertTrue(game.player().inventory().ofType(Scroll.class).stream()
                .anyMatch(scroll -> scroll.kind() == Scroll.Kind.REFACTORING));
    }
}
