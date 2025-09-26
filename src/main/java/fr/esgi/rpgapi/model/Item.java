package fr.esgi.rpgapi.model;

import fr.esgi.rpgapi.service.RandomService;

/**
 * Centralized definition of all game items.
 * This enum stores the list of items so it can be shared by events and the player's inventory.
 *
 * X stands for a random value between 1 and 3 (inclusive).
 */
public enum Item {
    // Negative, consumable (do not remain in inventory)
    PETARD("pétard", Target.HP, EffectType.NEGATIVE, true, false),
    BOULE_PUANTE("boule puante", Target.SP, EffectType.NEGATIVE, true, false),
    BOURSE_CORROSIVE("bourse corosive", Target.AP, EffectType.NEGATIVE, true, false),

    // Positive, remain in inventory
    DECORATION_MAGIQUE_DE_FORCE("décoration magique de force", Target.SP, EffectType.POSITIVE, false, true),
    DECORATION_MAGIQUE_DE_PROTECTION("découration magique de protection", Target.AP, EffectType.POSITIVE, false, true),

    // Positive, one-shot (does not remain in inventory)
    BAGUE_DE_VIE("bague de vie", Target.HP, EffectType.POSITIVE, false, false),

    // Useless but takes a slot (remains in inventory)
    GROS_OBJET_VALEUR("gros objet avec beaucoup de valeur", Target.NONE, EffectType.NONE, false, true);

    public enum Target { HP, SP, AP, NONE }
    public enum EffectType { POSITIVE, NEGATIVE, NONE }

    private final String displayName;
    private final Target target;
    private final EffectType effectType;
    private final boolean usesRandomX; // X in [1..3]
    private final boolean staysInInventory; // true if kept as an inventory item

    Item(String displayName, Target target, EffectType effectType, boolean usesRandomX, boolean staysInInventory) {
        this.displayName = displayName;
        this.target = target;
        this.effectType = effectType;
        this.usesRandomX = usesRandomX;
        this.staysInInventory = staysInInventory;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Target getTarget() {
        return target;
    }

    public EffectType getEffectType() {
        return effectType;
    }

    public boolean usesRandomX() {
        return usesRandomX;
    }

    public boolean staysInInventory() {
        return staysInInventory;
    }

    /**
     * Compute the delta (positive or negative) this item applies to its target.
     * For NONE target/effect, returns 0.
     */
    public int computeDelta(RandomService randomService) {
        if (effectType == EffectType.NONE || target == Target.NONE) {
            return 0;
        }
        int base = usesRandomX ? randomService.newRandom(3) : 1; // X in 1..3 or fixed +1
        return effectType == EffectType.NEGATIVE ? -base : base;
    }

    /**
     * Apply this item's effect to the given character, respecting stat bounds.
     * HP, SP, AP have max 10. HP min is 0 (death), SP min 0 (faint), AP min 0.
     * Returns true if the item should remain in inventory after application.
     */
    public boolean applyTo(Character character, RandomService randomService) {
        if (character == null) return staysInInventory;
        int delta = computeDelta(randomService);
        switch (target) {
            case HP -> character.setHealthPoints(bound(character.getHealthPoints() + delta, 0, 10));
            case SP -> character.setStrengthPoints(bound(character.getStrengthPoints() + delta, 0, 10));
            case AP -> character.setArmorPoints(bound(character.getArmorPoints() + delta, 0, 10));
            case NONE -> { /* no-op */ }
        }
        return staysInInventory;
    }

    private static int bound(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Find an Item by its display name (case-sensitive). Returns null if not found.
     */
    public static Item fromDisplayName(String name) {
        if (name == null) return null;
        for (Item i : values()) {
            if (i.displayName.equals(name)) return i;
        }
        return null;
    }
}
