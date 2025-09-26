package fr.esgi.rpgapi.controller;

import fr.esgi.rpgapi.dto.CharacterCreateRequest;
import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.service.CharacterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/character")
public class CharacterController {

    private final CharacterService characterService;

    public CharacterController(CharacterService characterService) {
        this.characterService = characterService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CharacterCreateRequest request) {
        try {
            Character created = characterService.createCharacter(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> get() {
        Character current = characterService.getCurrent();
        if (current == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No character created yet");
        }
        return ResponseEntity.ok(current);
    }
}
