package fr.esgi.rpgapi.repository;

import fr.esgi.rpgapi.model.Character;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CharacterRepository {

    private Character currentCharacter; // in-memory single instance

    public Character save(Character character) {
        this.currentCharacter = character;
        return this.currentCharacter;
    }

    public Optional<Character> findCurrent() {
        return Optional.ofNullable(currentCharacter);
    }

    public void clear() {
        this.currentCharacter = null;
    }
}
