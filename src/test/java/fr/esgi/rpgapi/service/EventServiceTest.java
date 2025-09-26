package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventServiceTest {

    private CharacterRepository repo;
    private EventService service;
    private RandomService randomService;

    @BeforeEach
    void setup() {
        repo = new CharacterRepository();
        randomService = mock(RandomService.class);
        // default: choose CHEST for simplicity
        when(randomService.newRandom(3)).thenReturn(1);
        service = new EventService(repo, randomService);
    }

    @Test
    @DisplayName("create event without character fails")
    void putEvent_noCharacter_fails() {
        assertThatThrownBy(() -> service.putEvent())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No character");
    }

    @Test
    @DisplayName("create event when character just created starts a new game (turn = 1) and sets a type")
    void putEvent_characterCreated_startsTurn1() {
        Character c = new Character(8, 8, 2);
        repo.save(c);

        Event e = service.putEvent();

        Character current = repo.findCurrent().orElseThrow();
        assertThat(current.getTurn()).isEqualTo(1);
        assertThat(current.getCurrentEvent()).isNotNull();
        assertThat(current.getCurrentEvent().getStatus()).isEqualTo(Event.Status.OPEN);
        assertThat(e.getTurn()).isEqualTo(1);
        assertThat(e.getType()).isEqualTo(Event.Type.CHEST);
        assertThat(e.getLevel()).isNull();
    }

    @Test
    @DisplayName("attempt to create event when one is ongoing returns current event")
    void putEvent_whenOngoing_returnsCurrent() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        Event first = service.putEvent();
        Event second = service.putEvent();
        assertThat(second).isSameAs(first);
        assertThat(repo.findCurrent().get().getTurn()).isEqualTo(1);
    }

    @Test
    @DisplayName("close an event via choice 1 and 2")
    void closeEvent_viaChoices() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        service.putEvent();
        Event after1 = service.choose(1);
        assertThat(after1.getStatus()).isEqualTo(Event.Status.CLOSED);

        // After closing, new put should create a new event on next turn
        // Configure next random for second event as ENEMY then level 7
        when(randomService.newRandom(3)).thenReturn(2);
        when(randomService.newRandom(10)).thenReturn(7);
        Event next = service.putEvent();
        assertThat(next.getTurn()).isEqualTo(2);
        assertThat(next.getStatus()).isEqualTo(Event.Status.OPEN);
        assertThat(next.getType()).isEqualTo(Event.Type.ENEMY);
        assertThat(next.getLevel()).isEqualTo(7);

        Event after2 = service.choose(2);
        assertThat(after2.getStatus()).isEqualTo(Event.Status.CLOSED);
        assertThat(repo.findCurrent().get().getCurrentEvent().getStatus()).isEqualTo(Event.Status.CLOSED);
    }

    @Test
    @DisplayName("attempt to create a new event after it was closed creates new one")
    void createAfterClosed_createsNew() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        Event e1 = service.putEvent();
        service.choose(1); // close
        // Next type THIEF with level 3
        when(randomService.newRandom(3)).thenReturn(3);
        when(randomService.newRandom(10)).thenReturn(3);
        Event e2 = service.putEvent();
        assertThat(e2).isNotSameAs(e1);
        assertThat(e2.getTurn()).isEqualTo(2);
        assertThat(repo.findCurrent().get().getTurn()).isEqualTo(2);
        assertThat(e2.getType()).isEqualTo(Event.Type.THIEF);
        assertThat(e2.getLevel()).isEqualTo(3);
    }

    @Test
    @DisplayName("choose -> invalid choice throws IllegalArgumentException")
    void choose_invalidChoice_fails() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        service.putEvent();
        assertThatThrownBy(() -> service.choose(3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only choices 1 or 2");
    }

    @Test
    @DisplayName("choose -> no character throws IllegalStateException")
    void choose_noCharacter_fails() {
        assertThatThrownBy(() -> service.choose(1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No character created yet");
    }

    @Test
    @DisplayName("choose -> no event throws IllegalStateException")
    void choose_noEvent_fails() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        assertThatThrownBy(() -> service.choose(1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No open event");
    }

    @Test
    @DisplayName("choose -> closed event throws IllegalStateException")
    void choose_closedEvent_fails() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        Event e = service.putEvent();
        e.setStatus(Event.Status.CLOSED);
        // persist closed state
        c.setCurrentEvent(e);
        repo.save(c);
        assertThatThrownBy(() -> service.choose(1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No open event to choose on");
    }

    @Test
    @DisplayName("putEvent -> unexpected random choice throws IllegalStateException")
    void putEvent_unexpectedRandomChoice_fails() {
        Character c = new Character(8, 8, 2);
        repo.save(c);
        // Force an invalid choice (not 1..3) to hit the default branch
        when(randomService.newRandom(3)).thenReturn(0);
        assertThatThrownBy(() -> service.putEvent())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unexpected random choice for event type");
    }
}
