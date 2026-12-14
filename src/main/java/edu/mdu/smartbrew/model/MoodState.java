package edu.mdu.smartbrew.model;

/**
 * Represents emotional states inferred in memory by the embedded camera mood detector.
 */
public enum MoodState {
    TIRED("Tired / Low Energy"),
    STRESSED("Stressed / Tense"),
    HAPPY("Happy / Upbeat"),
    RELAXED("Relaxed / Calm");

    private final String displayName;

    /**
     * Purpose: Constructs a MoodState with a descriptive label.
     *
     * @param displayName Expected input: human-readable mood description.
     */
    MoodState(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the descriptive mood label.
     *
     * @return Expected output: mood description string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
