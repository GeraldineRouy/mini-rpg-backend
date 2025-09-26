package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventWinConditionTest {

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
    @DisplayName("After 8th turn resolution, the player wins and no new events can start")
    void win_after_eight_turns() {
        // Create character with valid sum 18
        Character c = new Character(10, 5, 3);
        repo.save(c);

        // Force CHEST events; choose option 2 (ignore) to avoid randomness
        when(random.newRandom(3)).thenReturn(1); // always CHEST

        // Play 7 full turns
        for (int i = 0; i < 7; i++) {
            Event e = service.putEvent();
            assertThat(e.getTurn()).isEqualTo(i + 1);
            service.choose(2); // ignore chest, event closes
            assertThat(c.getCurrentEvent().getStatus()).isEqualTo(Event.Status.CLOSED);
        }

        // 8th turn
        Event turn8 = service.putEvent();
        assertThat(turn8.getTurn()).isEqualTo(8);
        Event resolved = service.choose(2);
        assertThat(resolved.getResultMessage()).contains("You won. Game over.");
        assertThat(c.getHealthPoints()).isGreaterThan(0);

        // Next event should be blocked due to win condition
        assertThatThrownBy(() -> service.putEvent())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("won");
    }
}
