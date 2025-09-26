package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.dto.CharacterCreateRequest;
import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.springframework.stereotype.Service;

@Service
public class CharacterService {

    private final CharacterRepository repository;
    private final RandomService randomService;

    public CharacterService(CharacterRepository repository, RandomService randomService) {
        this.repository = repository;
        this.randomService = randomService;
    }

    public Character createCharacter(CharacterCreateRequest request) {
        validate(request);
        Character character = new Character(request.name(), request.healthPoints(), request.strengthPoints(), request.armorPoints());
        // items list is empty by default in the model
        repository.save(character);
        return character;
    }

    public Character getCurrent() {
        return repository.findCurrent().orElse(null);
    }

    private void validate(CharacterCreateRequest request) throws IllegalArgumentException {
        String name = request.name();
        int hp = request.healthPoints();
        int sp = request.strengthPoints();
        int ap = request.armorPoints();

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must be provided");
        }
        if (hp < 1 || hp > 10) {
            throw new IllegalArgumentException("healthPoints must be between 1 and 10");
        }
        if (sp < 1 || sp > 10) {
            throw new IllegalArgumentException("strengthPoints must be between 1 and 10");
        }
        if (ap < 0 || ap > 10) {
            throw new IllegalArgumentException("armorPoints must be between 0 and 10");
        }
        if (hp + sp + ap != 18) {
            throw new IllegalArgumentException("sum of healthPoints, strengthPoints and armorPoints must be <= 18");
        }
    }

    // Future: adding items enforcing max 3
    public void addItem(Character character, String itemName) {
        if (character == null) return;
        character.getItems().add(itemName);
        if (character.getItems().size() > 3) {
            // remove a random item
            int idx = randomService.newRandom(character.getItems().size()) - 1; // newRandom is 1..max
            character.getItems().remove(idx);
        }
    }
}
