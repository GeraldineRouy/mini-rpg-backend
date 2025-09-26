package fr.esgi.rpgapi.service;

import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RandomService {
    private final Random randomNumbers;

    public RandomService(Random randomNumbers) {
        this.randomNumbers = randomNumbers;
    }

    public int newRandom(int max) {
        return randomNumbers.nextInt(max) + 1;
    }
}
