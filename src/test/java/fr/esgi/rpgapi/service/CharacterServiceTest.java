package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.dto.CharacterCreateRequest;
import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterServiceTest {

    @Mock
    CharacterRepository repository;

    @Mock
    RandomService randomService;

    @InjectMocks
    CharacterService service;

    @BeforeEach
    void setup() {
        // No-op; @InjectMocks will construct with mocks
    }

    @Test
    @DisplayName("createCharacter should validate and save character")
    void createCharacter_valid() {
        CharacterCreateRequest req = new CharacterCreateRequest("Alice", 8, 8, 2);

        Character created = service.createCharacter(req);

        // verify repository save called with a Character matching input
        ArgumentCaptor<Character> captor = ArgumentCaptor.forClass(Character.class);
        verify(repository).save(captor.capture());
        Character saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("Alice");
        assertThat(saved.getHealthPoints()).isEqualTo(8);
        assertThat(saved.getStrengthPoints()).isEqualTo(8);
        assertThat(saved.getArmorPoints()).isEqualTo(2);

        // service returns same object instance it saved in this simple impl
        assertThat(created).isSameAs(saved);
    }

    @Test
    @DisplayName("createCharacter should reject invalid totals")
    void createCharacter_sumToLow() {
        CharacterCreateRequest req = new CharacterCreateRequest("Bob", 10, 5, 2); // total 17
        assertThatThrownBy(() -> service.createCharacter(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sum");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("createCharacter should reject invalid totals")
    void createCharacter_sumToHigh() {
        CharacterCreateRequest req = new CharacterCreateRequest("Bob", 10, 5, 5); // total 20
        assertThatThrownBy(() -> service.createCharacter(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sum");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("createCharacter should reject out-of-range values")
    void createCharacter_invalidRanges() {
        // HP 0 invalid
        assertThatThrownBy(() -> service.createCharacter(new CharacterCreateRequest("X", 0, 9, 9)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("healthPoints");

        // Strength 11 invalid
        assertThatThrownBy(() -> service.createCharacter(new CharacterCreateRequest("X", 5, 11, 2)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strengthPoints");

        // Armor -1 invalid
        assertThatThrownBy(() -> service.createCharacter(new CharacterCreateRequest("X", 9, 9, -1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("armorPoints");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("addItem should trim items back to 3 by removing a random item (1..n mapping)")
    void addItem_trimsToMax3() {
        Character c = new Character(6, 6, 6);
        c.getItems().add("a");
        c.getItems().add("b");
        c.getItems().add("c");
        // When 4th is added, randomService.newRandom(4) will return 2 -> remove index 1 (0-based)
        when(randomService.newRandom(4)).thenReturn(2);

        service.addItem(c, "d");

        assertThat(c.getItems()).hasSize(3);
        // index 1 ("b") was removed
        assertThat(c.getItems()).containsExactly("a", "c", "d");
        verify(randomService).newRandom(4);
    }
}
