package edu.mdu.smartbrew.model;

/**
 * Enumerates flavored syrup options and their per-shot nutritional/inventory metadata.
 */
public enum SyrupType {
    NONE("No Syrup", 0.00, 0, 0, null, null),
    VANILLA("Vanilla Syrup", 0.40, 25, 6, "SYRUP_VANILLA", null),
    CARAMEL("Caramel Syrup", 0.45, 30, 7, "SYRUP_CARAMEL", Allergen.DAIRY),
    HAZELNUT("Hazelnut Syrup", 0.45, 28, 6, "SYRUP_HAZELNUT", Allergen.NUTS);

    private final String displayName;
    private final double costPerShot;
    private final int caloriesPerShot;
    private final int sugarGramsPerShot;
    private final String ingredientId;
    private final Allergen allergen;

    /**
     * Purpose: Constructs a SyrupType option with per-shot cost, nutrition, and allergen info.
     *
     * @param displayName       Expected input: user-facing syrup label.
     * @param costPerShot       Expected input: price per syrup pump in EUR.
     * @param caloriesPerShot   Expected input: calories added per pump.
     * @param sugarGramsPerShot Expected input: sugar grams added per pump.
     * @param ingredientId      Expected input: inventory ingredient key, or null for NONE.
     * @param allergen          Expected input: Allergen enum if applicable, otherwise null.
     */
    SyrupType(String displayName, double costPerShot, int caloriesPerShot,
              int sugarGramsPerShot, String ingredientId, Allergen allergen) {
        this.displayName = displayName;
        this.costPerShot = costPerShot;
        this.caloriesPerShot = caloriesPerShot;
        this.sugarGramsPerShot = sugarGramsPerShot;
        this.ingredientId = ingredientId;
        this.allergen = allergen;
    }

    /**
     * Purpose: Returns the user-facing syrup name.
     *
     * @return Expected output: syrup label string.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Purpose: Returns the price per syrup shot.
     *
     * @return Expected output: cost per shot in EUR.
     */
    public double getCostPerShot() {
        return costPerShot;
    }

    /**
     * Purpose: Returns calories per syrup shot.
     *
     * @return Expected output: kilocalories per shot.
     */
    public int getCaloriesPerShot() {
        return caloriesPerShot;
    }

    /**
     * Purpose: Returns sugar grams per syrup shot.
     *
     * @return Expected output: grams of sugar per shot.
     */
    public int getSugarGramsPerShot() {
        return sugarGramsPerShot;
    }

    /**
     * Purpose: Returns the inventory key corresponding to this syrup.
     *
     * @return Expected output: ingredient ID string, or null for NONE.
     */
    public String getIngredientId() {
        return ingredientId;
    }

    /**
     * Purpose: Returns the allergen associated with this syrup, if any.
     *
     * @return Expected output: Allergen enum or null.
     */
    public Allergen getAllergen() {
        return allergen;
    }
}
