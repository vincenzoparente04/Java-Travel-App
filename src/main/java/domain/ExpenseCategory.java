package domain;

public enum ExpenseCategory {
    TRANSPORT("Transport"),
    LODGING("Lodging"),
    FOOD("Food"),
    ACTIVITIES("Activities"),
    SHOPPING("Shopping"),
    OTHER("Other");

    private final String displayName;

    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
