package edu.mdu.smartbrew.model;

/**
 * Represents time-of-day contexts used by the recommendation engine.
 */
public enum TimeOfDay {
    MORNING("Morning (06:00 - 11:59)"),
    AFTERNOON("Afternoon (12:00 - 17:59)"),
    EVENING("Evening (18:00 - 23:59)");

    private final String displayName;

    /**
     * Purpose: Constructs a TimeOfDay constant with a display label.
     *
     * @param displayName Expected input: time period description.
     */
    TimeOfDay(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the formatted time-of-day description.
     *
     * @return Expected output: time-of-day label string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
