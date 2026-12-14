package edu.mdu.smartbrew.model;

/**
 * Represents selectable milk options along with price surcharge, calorie delta,
 * associated inventory ingredient key, and potential allergen tag.
 */
public enum MilkType {
    NONE("No Milk", 0.00, 0, null, null),
    WHOLE_MILK("Whole Dairy Milk", 0.30, 75, "WHOLE_MILK", Allergen.DAIRY),
    OAT_MILK("Oat Milk", 0.60, 60, "OAT_MILK", Allergen.GLUTEN),
    ALMOND_MILK("Almond Milk", 0.65, 35, "ALMOND_MILK", Allergen.NUTS),
    SOY_MILK("Soy Milk", 0.55, 50, "SOY_MILK", Allergen.SOY);

    private final String displayName;
    private final double extraCost;
    private final int extraCalories;
    private final String ingredientId;
    private final Allergen allergen;

    /**
     * Purpose: Constructs a MilkType option with pricing, nutrition, inventory, and allergen metadata.
     *
     * @param displayName   Expected input: display name of the milk option.
     * @param extraCost     Expected input: additional price in EUR.
     * @param extraCalories Expected input: additional kilocalories contributed by this milk.
     * @param ingredientId  Expected input: inventory key name, or null when no milk is used.
     * @param allergen      Expected input: associated Allergen enum, or null if allergen-free.
     */
    MilkType(String displayName, double extraCost, int extraCalories, String ingredientId, Allergen allergen) {
        this.displayName = displayName;
        this.extraCost = extraCost;
        this.extraCalories = extraCalories;
        this.ingredientId = ingredientId;
        this.allergen = allergen;
    }

    /**
     * Purpose: Returns the user-facing milk name.
     *
     * @return Expected output: display name string.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Purpose: Returns the additional price for selecting this milk type.
     *
     * @return Expected output: non-negative surcharge amount in EUR.
     */
    public double getExtraCost() {
        return extraCost;
    }

    /**
     * Purpose: Returns the additional calorie contribution of this milk option.
     *
     * @return Expected output: non-negative integer calorie delta.
     */
    public int getExtraCalories() {
        return extraCalories;
    }

    /**
     * Purpose: Returns the inventory identifier needed when dispensing this milk.
     *
     * @return Expected output: ingredient ID string, or null for NONE.
     */
    public String getIngredientId() {
        return ingredientId;
    }

    /**
     * Purpose: Returns the allergen associated with this milk option, if any.
     *
     * @return Expected output: Allergen enum value, or null if none.
     */
    public Allergen getAllergen() {
        return allergen;
    }
}
