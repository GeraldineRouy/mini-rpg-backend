package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventMechanicsTest {

    private CharacterRepository repo;
    private RandomService random;
    private EventService service;

    @BeforeEach
    void setup() {
        repo = new CharacterRepository();
        random = mock(RandomService.class);
        service = new EventService(repo, random);
    }

    @Test
    @DisplayName("CHEST choice1: bombs and buffs are applied as specified; choice2 does nothing")
    void chest_mechanics() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        // Force CHEST event
        when(random.newRandom(3)).thenReturn(1);
        Event e = service.putEvent();
        assertThat(e.getType()).isEqualTo(Event.Type.CHEST);

        // Case: explosive bomb (roll=1) with X=3
        when(random.newRandom(7)).thenReturn(1);
        when(random.newRandom(3)).thenReturn(3);
        service.choose(1);
        assertThat(c.getHealthPoints()).isEqualTo(5); // 8-3
        assertThat(c.getItems()).isEmpty();
        assertThat(c.getCurrentEvent().getStatus()).isEqualTo(Event.Status.CLOSED);

        // Next event CHEST again
        when(random.newRandom(3)).thenReturn(1);
        repo.save(c); // persist state
        Event e2 = service.putEvent();
        assertThat(e2.getType()).isEqualTo(Event.Type.CHEST);

        // Case: weapon decoration (roll=4) increases sp to 9 and adds item
        when(random.newRandom(7)).thenReturn(4);
        service.choose(1);
        assertThat(c.getStrengthPoints()).isEqualTo(9);
        assertThat(c.getItems()).hasSize(1);

        // choice 2: nothing happens
        when(random.newRandom(3)).thenReturn(1);
        Event e3 = service.putEvent();
        when(random.newRandom(7)).thenReturn(7); // would add big object if choice1
        service.choose(2);
        assertThat(c.getItems()).hasSize(1); // unchanged
    }

    @Test
    @DisplayName("ENEMY choice1: fight loop reduces enemy level and damages player until one is zero")
    void enemy_fight_loop() {
        Character c = new Character(10, 4, 2); // hp=10, sp=4, ap=2
        repo.save(c);
        // Create ENEMY level 5
        when(random.newRandom(3)).thenReturn(2);
        when(random.newRandom(10)).thenReturn(5);
        Event e = service.putEvent();
        assertThat(e.getType()).isEqualTo(Event.Type.ENEMY);
        assertThat(e.getLevel()).isEqualTo(5);

        // Round simulations:
        // playerAttack = random(4) -> 3, enemyAttack = random(level=5)+1 -> (2)+1 = 3, damage = max(0,3-2)=1
        // enemyLevel=5-3=2, hp=10-1=9
        // next: playerAttack=2, enemyAttack = random(2)+1 -> (1)+1=2, damage=max(0,2-2)=0
        // enemyLevel=2-2=0, stop
        when(random.newRandom(4)).thenReturn(3, 2);
        when(random.newRandom(5)).thenReturn(2); // first enemy attack
        when(random.newRandom(2)).thenReturn(1); // second enemy attack

        service.choose(1);

        assertThat(c.getHealthPoints()).isEqualTo(9);
        assertThat(c.getCurrentEvent().getLevel()).isEqualTo(0);
        assertThat(c.getCurrentEvent().getStatus()).isEqualTo(Event.Status.CLOSED);
    }

    @Test
    @DisplayName("ENEMY choice2: flee causes damage random(level)-ap, min 0")
    void enemy_flee_damage() {
        Character c = new Character(7, 5, 1);
        repo.save(c);
        when(random.newRandom(3)).thenReturn(2);
        when(random.newRandom(10)).thenReturn(6); // level=6
        service.putEvent();

        when(random.newRandom(6)).thenReturn(2); // enemyAttack=2, damage=max(0,2-1)=1
        service.choose(2);
        assertThat(c.getHealthPoints()).isEqualTo(6);
    }

    @Test
    @DisplayName("THIEF choice1: lose one random item if any")
    void thief_choice1_lose_item() {
        Character c = new Character(6, 6, 6);
        c.getItems().add("A");
        c.getItems().add("B");
        c.getItems().add("C");
        repo.save(c);
        when(random.newRandom(3)).thenReturn(3);
        when(random.newRandom(10)).thenReturn(4); // level
        service.putEvent();

        when(random.newRandom(3)).thenReturn(2); // remove index 1 (B)
        service.choose(1);
        assertThat(c.getItems()).containsExactly("A", "C");
        assertThat(c.getCurrentEvent().getStatus()).isEqualTo(Event.Status.CLOSED);
    }

    @Test
    @DisplayName("THIEF choice2: catch success does nothing; else lose item and life")
    void thief_choice2_catch_logic() {
        Character c = new Character(5, 3, 1);
        c.getItems().add("only");
        repo.save(c);
        when(random.newRandom(3)).thenReturn(3);
        when(random.newRandom(10)).thenReturn(3); // level=3
        service.putEvent();

        // Case 1: success random(sp)+1 > level: random(3)=3 -> 3+1=4>3
        when(random.newRandom(3)).thenReturn(3);
        service.choose(2);
        assertThat(c.getHealthPoints()).isEqualTo(5);
        assertThat(c.getItems()).containsExactly("only");

        // New thief event
        when(random.newRandom(3)).thenReturn(3);
        when(random.newRandom(10)).thenReturn(3);
        service.putEvent();

        // Case 2: fail random(sp)+1 -> random(3)=1 -> 2<=level, then lose item and lose hp: random(3)=2 -> damage=max(0,2-1)=1
        when(random.newRandom(3)).thenReturn(1, 2);
        service.choose(2);
        assertThat(c.getHealthPoints()).isEqualTo(4);
        assertThat(c.getItems()).isEmpty();
    }
}
