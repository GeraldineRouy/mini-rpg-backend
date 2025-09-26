package fr.esgi.rpgapi.dto;

public record CharacterCreateRequest(String name, int healthPoints, int strengthPoints, int armorPoints) {
}
