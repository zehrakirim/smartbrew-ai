package edu.mdu.smartbrew.model;

/**
 * Represents simulated external weather conditions used for context-aware drink scoring.
 */
public enum WeatherCondition {
    COLD_RAINY("Cold & Rainy (6 C)"),
    MILD_CLOUDY("Mild & Cloudy (15 C)"),
    HOT_SUNNY("Hot & Sunny (28 C)");

    private final String displayName;

    /**
     * Purpose: Constructs a WeatherCondition with a descriptive summary.
     *
     * @param displayName Expected input: weather label with approximate temperature.
     */
    WeatherCondition(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the human-readable weather description.
     *
     * @return Expected output: weather summary string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
