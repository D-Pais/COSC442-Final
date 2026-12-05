package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void playerGoldEquipmentExperienceAndKillsWork() {
        Player player = new Player("Ada", new Position(1, 1));
        player.addGold(100);
        assertTrue(player.spendGold(40));
        assertEquals(60, player.gold());
        assertFalse(player.spendGold(-1));

        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);
        assertTrue(player.isEquipped(weapon));
        assertEquals(weapon, player.weapon());

        player.addExperience(8);
        assertEquals(8, player.experience());
        assertEquals(0, player.level() - 1);
        player.recordKill();
        assertEquals(1, player.kills());
    }

    @Test
    void hungerSatietyAndLevelUpBehaviorWork() {
        Player player = new Player("Ada", new Position(1, 1));
        assertEquals(Player.Hunger.FED, player.hunger());
        player.eat(500);
        assertTrue(player.satiety() <= Player.MAX_SATIETY);

        player.gainExperience(20, new SplitMixRng(1L));
        assertTrue(player.level() >= 3);
        assertTrue(player.perkChoices().size() > 0 || player.level() < 3);

        player.choosePerk(Perk.FOOTWORK, new SplitMixRng(2L));
        assertTrue(player.hasPerk(Perk.FOOTWORK) || !player.perkChoices().contains(Perk.FOOTWORK));
    }
}
