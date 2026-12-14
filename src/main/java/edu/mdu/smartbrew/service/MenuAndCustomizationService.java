package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.NutritionSummary;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.UserProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides catalog browsing by category, real-time nutritional & price recalculation,
 * allergen conflict detection, and saved custom recipe management for one-touch ordering.
 */
public class MenuAndCustomizationService {
    private final List<Beverage> catalog = new ArrayList<>();
    private int nextRecipeSeq = 2;

    /**
     * Purpose: Initializes the SmartBrew AI catalog with beverages across all four categories.
     */
    public MenuAndCustomizationService() {
        seedCatalog();
    }

    /**
     * Purpose: Populates the catalog with realistic beverages, base recipes, and allergen tags.
     */
    private void seedCatalog() {
        catalog.add(new Beverage("B1", "Classic Espresso", BeverageCategory.ESPRESSO,
                "Rich, concentrated single-origin espresso shot.",
                2.20, 10, 0, true, false,
                MilkType.NONE, CoffeeStrength.STRONG, Temperature.HOT,
                Map.of("WATER", 60, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B2", "Caffe Latte", BeverageCategory.MILK_BASED,
                "Velvety espresso balanced with steamed milk.",
                3.40, 15, 1, true, true,
                MilkType.WHOLE_MILK, CoffeeStrength.MEDIUM, Temperature.HOT,
                Map.of("WATER", 90, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B3", "Cappuccino", BeverageCategory.MILK_BASED,
                "Classic Italian espresso topped with airy micro-foam.",
                3.30, 15, 1, true, true,
                MilkType.WHOLE_MILK, CoffeeStrength.MEDIUM, Temperature.HOT,
                Map.of("WATER", 80, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B4", "Americano", BeverageCategory.ESPRESSO,
                "Smooth espresso lengthened with hot filtered water.",
                2.60, 12, 0, true, false,
                MilkType.NONE, CoffeeStrength.MEDIUM, Temperature.EXTRA_HOT,
                Map.of("WATER", 180, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B5", "Artisan Hot Chocolate", BeverageCategory.CHOCOLATE,
                "Creamy organic cocoa whisked into steamed milk.",
                3.50, 140, 18, false, true,
                MilkType.WHOLE_MILK, CoffeeStrength.MILD, Temperature.HOT,
                Map.of("WATER", 80, "COCOA_POWDER", 25, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B6", "Caffe Mocha", BeverageCategory.CHOCOLATE,
                "Double espresso fused with organic cocoa and steamed milk.",
                3.90, 130, 14, true, true,
                MilkType.WHOLE_MILK, CoffeeStrength.STRONG, Temperature.HOT,
                Map.of("WATER", 80, "COCOA_POWDER", 20, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B7", "Iced Cold Brew", BeverageCategory.COLD_BREW,
                "Slow-steeped chilled coffee served crisp over ice.",
                3.20, 15, 0, true, true,
                MilkType.NONE, CoffeeStrength.STRONG, Temperature.ICED,
                Map.of("WATER", 180, "CUPS", 1), Set.of()));

        catalog.add(new Beverage("B8", "Iced Oat Latte", BeverageCategory.COLD_BREW,
                "Chilled espresso over creamy plant-based oat milk.",
                3.80, 20, 2, true, true,
                MilkType.OAT_MILK, CoffeeStrength.MEDIUM, Temperature.ICED,
                Map.of("WATER", 90, "CUPS", 1), Set.of()));
    }

    /**
     * Purpose: Returns an unmodifiable list of all beverages in the catalog.
     *
     * @return Expected output: full list of Beverage items.
     */
    public List<Beverage> getAllBeverages() {
        return Collections.unmodifiableList(catalog);
    }

    /**
     * Purpose: Filters the beverage catalog by a specific menu category.
     *
     * @param category Expected input: BeverageCategory to filter by.
     * @return Expected output: list of matching Beverage items.
     */
    public List<Beverage> getBeveragesByCategory(BeverageCategory category) {
        List<Beverage> matches = new ArrayList<>();
        for (Beverage b : catalog) {
            if (b.getCategory() == category) {
                matches.add(b);
            }
        }
        return matches;
    }

    /**
     * Purpose: Finds a beverage in the catalog by its ID.
     *
     * @param beverageId Expected input: beverage ID string (case-insensitive).
     * @return Expected output: matching Beverage object, or null if not found.
     */
    public Beverage findBeverageById(String beverageId) {
        if (beverageId == null) {
            return null;
        }
        for (Beverage b : catalog) {
            if (b.getId().equalsIgnoreCase(beverageId.trim())) {
                return b;
            }
        }
        return null;
    }

    /**
     * Purpose: Calculates real-time price and nutritional totals for a beverage and customization.
     *
     * @param beverage      Expected input: base Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: NutritionSummary with rounded EUR price, calories, caffeine, and sugar.
     */
    public NutritionSummary calculateNutritionAndPrice(Beverage beverage, BeverageCustomization customization) {
        double milkDelta = beverage.isSupportsMilk() ? customization.getMilkType().getExtraCost() : 0.0;
        double strengthDelta = beverage.isUsesEspressoBeans() ? customization.getCoffeeStrength().getExtraCost() : 0.0;
        double syrupDelta = customization.getSyrupType().getCostPerShot() * customization.getSyrupShots();
        double total = Math.round((beverage.getBasePrice() + milkDelta + strengthDelta + syrupDelta) * 100.0) / 100.0;

        int calories = beverage.getBaseCalories()
                + (beverage.isSupportsMilk() ? customization.getMilkType().getExtraCalories() : 0)
                + customization.getSyrupType().getCaloriesPerShot() * customization.getSyrupShots();
        int caffeine = beverage.isUsesEspressoBeans() ? customization.getCoffeeStrength().getCaffeineMg() : 10;
        int sugar = beverage.getBaseSugarGrams()
                + customization.getSyrupType().getSugarGramsPerShot() * customization.getSyrupShots();

        return new NutritionSummary(total, calories, caffeine, sugar);
    }

    /**
     * Purpose: Determines all allergens present in a beverage with the selected customization.
     *
     * @param beverage      Expected input: base Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: set of active Allergen enum values.
     */
    public Set<Allergen> getActiveAllergens(Beverage beverage, BeverageCustomization customization) {
        Set<Allergen> active = EnumSet.noneOf(Allergen.class);
        active.addAll(beverage.getIntrinsicAllergens());
        if (beverage.isSupportsMilk() && customization.getMilkType().getAllergen() != null) {
            active.add(customization.getMilkType().getAllergen());
        }
        if (customization.getSyrupShots() > 0 && customization.getSyrupType().getAllergen() != null) {
            active.add(customization.getSyrupType().getAllergen());
        }
        return active;
    }

    /**
     * Purpose: Finds which allergens in a customized drink conflict with a user's saved allergen profile.
     *
     * @param user          Expected input: logged-in UserProfile (may be null for guests).
     * @param beverage      Expected input: base Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: set of conflicting Allergen tags (empty for guests or safe drinks).
     */
    public Set<Allergen> getMatchingUserAllergens(UserProfile user, Beverage beverage,
                                                  BeverageCustomization customization) {
        if (user == null || user.getAllergens().isEmpty()) {
            return Collections.emptySet();
        }
        Set<Allergen> active = getActiveAllergens(beverage, customization);
        active.retainAll(user.getAllergens());
        return active;
    }

    /**
     * Purpose: Saves a named custom beverage recipe to the logged-in user's profile.
     *
     * @param user          Expected input: authenticated UserProfile.
     * @param recipeName    Expected input: custom name chosen by the user.
     * @param beverage      Expected input: base Beverage.
     * @param customization Expected input: customized parameters to store.
     * @return Expected output: newly created SavedRecipe, or null if user/name invalid.
     */
    public SavedRecipe saveCustomRecipe(UserProfile user, String recipeName,
                                        Beverage beverage, BeverageCustomization customization) {
        if (user == null || recipeName == null || recipeName.isBlank() || beverage == null) {
            return null;
        }
        String recipeId = "R" + (nextRecipeSeq++);
        SavedRecipe recipe = new SavedRecipe(recipeId, recipeName.trim(), beverage.getId(), customization);
        user.addSavedRecipe(recipe);
        return recipe;
    }

    /**
     * Purpose: Updates the name or customization of an existing saved recipe in a user's profile.
     *
     * @param recipe           Expected input: existing SavedRecipe to update.
     * @param newName          Expected input: new recipe name (or null/blank to keep existing).
     * @param newCustomization Expected input: updated BeverageCustomization (or null to keep existing).
     */
    public void modifySavedRecipe(SavedRecipe recipe, String newName, BeverageCustomization newCustomization) {
        if (recipe == null) {
            return;
        }
        if (newName != null && !newName.isBlank()) {
            recipe.setRecipeName(newName.trim());
        }
        if (newCustomization != null) {
            recipe.setCustomization(newCustomization);
        }
    }
}
