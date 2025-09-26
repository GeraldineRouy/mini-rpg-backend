package fr.esgi.rpgapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/apphealth")
public class HealthController {
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }
}
