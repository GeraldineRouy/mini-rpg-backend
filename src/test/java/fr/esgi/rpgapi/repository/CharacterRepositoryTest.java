package fr.esgi.rpgapi.repository;

import fr.esgi.rpgapi.model.Character;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CharacterRepositoryTest {

    @Test
    @DisplayName("save/findCurrent/clear should manage in-memory character")
    void repository_basicFlow() {
        CharacterRepository repo = new CharacterRepository();
        assertThat(repo.findCurrent()).isEmpty();

        Character c = new Character(5, 8, 5);
        repo.save(c);

        assertThat(repo.findCurrent()).isPresent();
        assertThat(repo.findCurrent().get()).isSameAs(c);

        repo.clear();
        assertThat(repo.findCurrent()).isEmpty();
    }
}
