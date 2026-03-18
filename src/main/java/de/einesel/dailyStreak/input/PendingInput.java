package de.einesel.dailyStreak.input;

public class PendingInput {
    private final InputType type;
    private final int day;

    public PendingInput(InputType type, int day) {
        this.type = type;
        this.day = day;
    }

    public InputType getType() {
        return type;
    }

    public int getDay() {
        return day;
    }
}
