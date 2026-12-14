package edu.mdu.smartbrew.model;

/**
 * Enumerates common dietary allergens tracked by user profiles and beverage recipes.
 */
public enum Allergen {
    DAIRY("Dairy"),
    NUTS("Tree Nuts"),
    SOY("Soy"),
    GLUTEN("Gluten");

    private final String displayName;

    /**
     * Purpose: Constructs an Allergen constant with its human-readable label.
     *
     * @param displayName Expected input: non-null display name of the allergen.
     */
    Allergen(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the human-readable name of the allergen for UI warnings.
     *
     * @return Expected output: display label string (e.g., "Dairy").
     */
    public String getDisplayName() {
        return displayName;
    }
}
