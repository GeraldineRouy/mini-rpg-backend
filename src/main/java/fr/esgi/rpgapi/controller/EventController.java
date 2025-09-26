package fr.esgi.rpgapi.controller;

import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PutMapping("/event")
    public ResponseEntity<?> putEvent() {
        try {
            Event e = eventService.putEvent();
            return ResponseEntity.ok(e);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @PostMapping("/event/{choice}")
    public ResponseEntity<?> choose(@PathVariable int choice) {
        try {
            Event e = eventService.choose(choice);
            return ResponseEntity.ok(e);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
}
