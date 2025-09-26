package fr.esgi.rpgapi.model;

import java.util.ArrayList;
import java.util.List;

public class Character {
    private String name; // player's chosen name
    private int healthPoints; // 1..10 (0 = mort)
    private int strengthPoints; // 1..10 (0 = évanouissement)
    private int armorPoints; // 0..10
    private List<String> items = new ArrayList<>(); // initially empty; max 3 (enforced by service when adding)

    // Game state
    private int turn = 0; // initialized to 0 when character is created
    private Event currentEvent; // null if no ongoing event

    public Character() {}

    public Character(int healthPoints, int strengthPoints, int armorPoints) {
        this.healthPoints = healthPoints;
        this.strengthPoints = strengthPoints;
        this.armorPoints = armorPoints;
    }

    public Character(String name, int healthPoints, int strengthPoints, int armorPoints) {
        this.name = name;
        this.healthPoints = healthPoints;
        this.strengthPoints = strengthPoints;
        this.armorPoints = armorPoints;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHealthPoints() {
        return healthPoints;
    }

    public void setHealthPoints(int healthPoints) {
        this.healthPoints = healthPoints;
    }

    public int getStrengthPoints() {
        return strengthPoints;
    }

    public void setStrengthPoints(int strengthPoints) {
        this.strengthPoints = strengthPoints;
    }

    public int getArmorPoints() {
        return armorPoints;
    }

    public void setArmorPoints(int armorPoints) {
        this.armorPoints = armorPoints;
    }

    public List<String> getItems() {
        return items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public Event getCurrentEvent() {
        return currentEvent;
    }

    public void setCurrentEvent(Event currentEvent) {
        this.currentEvent = currentEvent;
    }
}
