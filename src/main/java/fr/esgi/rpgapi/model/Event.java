package fr.esgi.rpgapi.model;

public class Event {
    public enum Status { OPEN, CLOSED }
    public enum Type { CHEST, ENEMY, THIEF }

    private int turn; // the turn at which the event was created
    private Status status = Status.OPEN;
    private Type type; // randomly chosen when event starts
    private Integer level; // only for ENEMY or THIEF (1..10), null otherwise

    // New fields for UX requirements
    private String choice1Description; // description for choice 1
    private String choice2Description; // description for choice 2
    private String resultMessage; // textual outcome when event is resolved

    public Event() {}

    public Event(int turn) {
        this.turn = turn;
        this.status = Status.OPEN;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public boolean isOpen() {
        return this.status == Status.OPEN;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getChoice1Description() {
        return choice1Description;
    }

    public void setChoice1Description(String choice1Description) {
        this.choice1Description = choice1Description;
    }

    public String getChoice2Description() {
        return choice2Description;
    }

    public void setChoice2Description(String choice2Description) {
        this.choice2Description = choice2Description;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }
}
