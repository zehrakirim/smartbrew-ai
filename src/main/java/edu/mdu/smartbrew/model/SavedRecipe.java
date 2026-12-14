package edu.mdu.smartbrew.model;

/**
 * Represents a named custom beverage recipe saved in a user's profile for one-touch ordering.
 */
public class SavedRecipe {
    private final String recipeId;
    private String recipeName;
    private final String baseBeverageId;
    private BeverageCustomization customization;

    /**
     * Purpose: Constructs a SavedRecipe entry bound to a base beverage and customization.
     *
     * @param recipeId       Expected input: unique identifier for the saved recipe.
     * @param recipeName     Expected input: user-assigned display name (e.g., "Morning Oat Kick").
     * @param baseBeverageId Expected input: catalog beverage ID (e.g., "B2").
     * @param customization  Expected input: BeverageCustomization parameters to store.
     */
    public SavedRecipe(String recipeId, String recipeName, String baseBeverageId,
                       BeverageCustomization customization) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.baseBeverageId = baseBeverageId;
        this.customization = customization.copy();
    }

    /**
     * Purpose: Returns the unique recipe identifier.
     *
     * @return Expected output: recipe ID string.
     */
    public String getRecipeId() {
        return recipeId;
    }

    /**
     * Purpose: Returns the user-chosen name of this saved recipe.
     *
     * @return Expected output: recipe name string.
     */
    public String getRecipeName() {
        return recipeName;
    }

    /**
     * Purpose: Renames this saved recipe.
     *
     * @param recipeName Expected input: non-empty new recipe name.
     */
    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }

    /**
     * Purpose: Returns the ID of the underlying catalog beverage.
     *
     * @return Expected output: base beverage ID string.
     */
    public String getBaseBeverageId() {
        return baseBeverageId;
    }

    /**
     * Purpose: Returns a copy of the stored customization settings.
     *
     * @return Expected output: BeverageCustomization copy.
     */
    public BeverageCustomization getCustomization() {
        return customization.copy();
    }

    /**
     * Purpose: Replaces the stored customization parameters when a user modifies a saved recipe.
     *
     * @param customization Expected input: updated BeverageCustomization instance.
     */
    public void setCustomization(BeverageCustomization customization) {
        this.customization = customization.copy();
    }
}
