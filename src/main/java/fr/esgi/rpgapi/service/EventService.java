package fr.esgi.rpgapi.service;

import fr.esgi.rpgapi.model.Character;
import fr.esgi.rpgapi.model.Event;
import fr.esgi.rpgapi.repository.CharacterRepository;
import org.springframework.stereotype.Service;

@Service
public class EventService {

    private final CharacterRepository repository;
    private final RandomService randomService;

    public EventService(CharacterRepository repository, RandomService randomService) {
        this.repository = repository;
        this.randomService = randomService;
    }

    /**
     * Create a new event for the next turn, or return the current open event if any.
     * @return the current or newly created Event
     */
    public Event putEvent() {
        Character c = repository.findCurrent().orElse(null);
        if (c == null) {
            throw new IllegalStateException("No character created yet");
        }
        if (c.getHealthPoints() <= 0) {
            throw new IllegalStateException("Game over: the character has 0 HP");
        }
        if (c.getCurrentEvent() != null && c.getCurrentEvent().isOpen()) {
            return c.getCurrentEvent();
        }
        // Win condition: after 8 turns, the game is over (win)
        if (c.getTurn() >= 8) {
            throw new IllegalStateException("Game over: you won after 8 turns");
        }
        // new turn starts when creating an event
        int nextTurn = c.getTurn() + 1;
        c.setTurn(nextTurn);
        Event e = new Event(nextTurn);
        // Randomly choose event type 1..3
        int choice = randomService.newRandom(3);
        switch (choice) {
            case 1 -> {
                e.setType(Event.Type.CHEST);
                e.setLevel(null);
                e.setChoice1Description("Open the chest");
                e.setChoice2Description("Ignore the chest");
            }
            case 2 -> {
                e.setType(Event.Type.ENEMY);
                e.setLevel(randomService.newRandom(10));
                e.setChoice1Description("Fight");
                e.setChoice2Description("Flee");
            }
            case 3 -> {
                e.setType(Event.Type.THIEF);
                e.setLevel(randomService.newRandom(10));
                e.setChoice1Description("Let him go");
                e.setChoice2Description("Try to catch");
            }
            default -> throw new IllegalStateException("Unexpected random choice for event type: " + choice);
        }
        c.setCurrentEvent(e);
        repository.save(c); // persist the updated character state
        return e;
    }

    /**
     * Apply a choice (1 or 2) to the current event, closing it implementing game mechanics.
     */
    public Event choose(int choice) {
        if (choice != 1 && choice != 2) {
            throw new IllegalArgumentException("Only choices 1 or 2 are allowed");
        }
        Character c = repository.findCurrent().orElse(null);
        if (c == null) {
            throw new IllegalStateException("No character created yet");
        }
        Event e = c.getCurrentEvent();
        if (e == null || !e.isOpen()) {
            throw new IllegalStateException("No open event to choose on");
        }

        String result;
        switch (e.getType()) {
            case CHEST -> result = handleChest(c, e, choice);
            case ENEMY -> result = handleEnemy(c, e, choice);
            case THIEF -> result = handleThief(c, e, choice);
            default -> result = null;
        }

        if (c.getHealthPoints() <= 0) {
            result = (result == null ? "" : result + " ") + "You died. Game over.";
        } else if (e.getTurn() >= 8) {
            // Win condition: after resolving the 8th turn event and still alive
            result = (result == null ? "" : result + " ") + "You won. Game over.";
        }
        e.setResultMessage(result);

        // Close event at the end of the resolution
        e.setStatus(Event.Status.CLOSED);
        c.setCurrentEvent(e);
        repository.save(c);
        return e;
    }

    private String handleChest(Character c, Event e, int choice) {
        if (choice == 2) {
            // do nothing
            return "You ignored the chest.";
        }
        // choice 1: take a random item among 7
        int roll = randomService.newRandom(7);
        // 1: explosive bomb (hp - X)
        // 2: poison bomb (sp - X)
        // 3: acid bomb (ap - X)
        // 4: weapon decoration (sp + 1, max 10) and add to inventory
        // 5: armor decoration (ap + 1, max 10) and add to inventory
        // 6: life ring (hp + 1, max 10)
        // 7: big valuable object (no effect except taking inventory slot)
        switch (roll) {
            case 1 -> {
                int x = randomService.newRandom(3);
                c.setHealthPoints(Math.max(0, c.getHealthPoints() - x));
                return "An explosive bomb hurts you by " + x + " HP.";
            }
            case 2 -> {
                int x = randomService.newRandom(3);
                c.setStrengthPoints(Math.max(0, c.getStrengthPoints() - x));
                return "A poison bomb reduces your strength by " + x + ".";
            }
            case 3 -> {
                int x = randomService.newRandom(3);
                c.setArmorPoints(Math.max(0, c.getArmorPoints() - x));
                return "An acid bomb reduces your armor by " + x + ".";
            }
            case 4 -> {
                c.setStrengthPoints(Math.min(10, c.getStrengthPoints() + 1));
                addItemWithTrim(c, "décoration d’arme magique");
                return "You found a weapon decoration. Strength +1.";
            }
            case 5 -> {
                c.setArmorPoints(Math.min(10, c.getArmorPoints() + 1));
                addItemWithTrim(c, "découration d’armure magique");
                return "You found an armor decoration. Armor +1.";
            }
            case 6 -> {
                c.setHealthPoints(Math.min(10, c.getHealthPoints() + 1));
                return "You found a life ring. Health +1.";
            }
            case 7 -> {
                addItemWithTrim(c, "gros objet avec beaucoup de valeur");
                return "You found a big valuable object.";
            }
            default -> { return null; }
        }
    }

    private String handleEnemy(Character c, Event e, int choice) {
        int level = e.getLevel() == null ? 1 : e.getLevel();
        int ap = c.getArmorPoints();
        int sp = c.getStrengthPoints();
        if (choice == 2) {
            // flee: enemy attempts to hit with random(level)
            int enemyAttack = randomService.newRandom(level);
            int damage = Math.max(0, enemyAttack - ap);
            c.setHealthPoints(Math.max(0, c.getHealthPoints() - damage));
            return "You fled and took " + damage + " damage.";
        }
        // choice 1: fight until player hp==0 or enemy level==0
        int enemyLevel = level;
        int totalDamage = 0;
        while (c.getHealthPoints() > 0 && enemyLevel > 0) {
            int playerAttack = sp > 0 ? randomService.newRandom(sp) : 0;
            int enemyAttack = randomService.newRandom(Math.max(1, enemyLevel)) + 1; // as per spec
            // apply effects
            enemyLevel = Math.max(0, enemyLevel - playerAttack);
            int damage = Math.max(0, enemyAttack - ap);
            totalDamage += damage;
            c.setHealthPoints(Math.max(0, c.getHealthPoints() - damage));
        }
        // write back possibly reduced enemy level
        e.setLevel(enemyLevel);
        return "You fought the enemy. Enemy level now " + enemyLevel + ". You took " + totalDamage + " total damage.";
    }

    private String handleThief(Character c, Event e, int choice) {
        int level = e.getLevel() == null ? 1 : e.getLevel();
        int ap = c.getArmorPoints();
        int sp = c.getStrengthPoints();
        if (choice == 1) {
            int before = c.getItems().size();
            removeRandomItemIfAny(c);
            int after = c.getItems().size();
            return before > after ? "You let the thief go and lost one item." : "You let the thief go but had no items to lose.";
        }
        // choice 2: try to catch with random(sp)+1
        int chase = (sp > 0 ? randomService.newRandom(sp) : 0) + 1;
        if (chase > level) {
            // nothing happens
            return "You caught up with the thief. Nothing happened.";
        }
        // else: lose one random item and lose hp: random(level) - ap
        int before = c.getItems().size();
        removeRandomItemIfAny(c);
        int enemyAttack = randomService.newRandom(level);
        int damage = Math.max(0, enemyAttack - ap);
        c.setHealthPoints(Math.max(0, c.getHealthPoints() - damage));
        boolean lost = before > c.getItems().size();
        return (lost ? "The thief stole one item. " : "") + "You were hurt and took " + damage + " damage.";
    }

    private void addItemWithTrim(Character c, String itemName) {
        c.getItems().add(itemName);
        if (c.getItems().size() > 3) {
            int idx = randomService.newRandom(c.getItems().size()) - 1;
            c.getItems().remove(idx);
        }
    }

    private void removeRandomItemIfAny(Character c) {
        if (c.getItems().isEmpty()) return;
        if (c.getItems().size() == 1) {
            // deterministic removal avoids relying on random when there is only one item
            c.getItems().remove(0);
            return;
        }
        int idx = randomService.newRandom(c.getItems().size()) - 1;
        if (idx < 0 || idx >= c.getItems().size()) {
            // extra safety in case of mocked RandomService returning unexpected values
            idx = 0;
        }
        c.getItems().remove(idx);
    }
}
