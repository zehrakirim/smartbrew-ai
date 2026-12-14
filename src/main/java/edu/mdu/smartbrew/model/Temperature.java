package edu.mdu.smartbrew.model;

/**
 * Defines beverage serving temperatures supported by the machine thermal unit.
 */
public enum Temperature {
    ICED("Iced (4 C)"),
    WARM("Warm (55 C)"),
    HOT("Hot (70 C)"),
    EXTRA_HOT("Extra Hot (82 C)");

    private final String displayName;

    /**
     * Purpose: Constructs a Temperature option with a display label.
     *
     * @param displayName Expected input: label including target temperature.
     */
    Temperature(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the formatted temperature label.
     *
     * @return Expected output: display label string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
