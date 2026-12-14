package edu.mdu.smartbrew.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Represents a base beverage item in the SmartBrew AI catalog, including pricing,
 * default customization, baseline nutrition, ingredient recipe, and intrinsic allergens.
 */
public class Beverage {
    private final String id;
    private final String name;
    private final BeverageCategory category;
    private final String description;
    private final double basePrice;
    private final int baseCalories;
    private final int baseSugarGrams;
    private final boolean usesEspressoBeans;
    private final boolean supportsMilk;
    private final MilkType defaultMilk;
    private final CoffeeStrength defaultStrength;
    private final Temperature defaultTemperature;
    private final Map<String, Integer> baseIngredients;
    private final Set<Allergen> intrinsicAllergens;

    /**
     * Purpose: Constructs a catalog Beverage definition with nutrition, defaults, and recipe ingredients.
     *
     * @param id                 Expected input: unique beverage ID (e.g., "B1").
     * @param name               Expected input: display name of the drink.
     * @param category           Expected input: menu category.
     * @param description        Expected input: short taste description.
     * @param basePrice          Expected input: base price in EUR before optional add-ons.
     * @param baseCalories       Expected input: base calories excluding optional milk/syrup.
     * @param baseSugarGrams     Expected input: base sugar grams excluding syrup.
     * @param usesEspressoBeans  Expected input: true if drink brews coffee beans.
     * @param supportsMilk       Expected input: true if drink accepts milk customization.
     * @param defaultMilk        Expected input: default MilkType for this beverage.
     * @param defaultStrength    Expected input: default CoffeeStrength preset.
     * @param defaultTemperature Expected input: default serving Temperature.
     * @param baseIngredients    Expected input: map of ingredient IDs to required base quantities.
     * @param intrinsicAllergens Expected input: set of base allergens inherent to the drink (e.g., cocoa dairy trace).
     */
    public Beverage(String id, String name, BeverageCategory category, String description,
                    double basePrice, int baseCalories, int baseSugarGrams,
                    boolean usesEspressoBeans, boolean supportsMilk,
                    MilkType defaultMilk, CoffeeStrength defaultStrength, Temperature defaultTemperature,
                    Map<String, Integer> baseIngredients, Set<Allergen> intrinsicAllergens) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.basePrice = basePrice;
        this.baseCalories = baseCalories;
        this.baseSugarGrams = baseSugarGrams;
        this.usesEspressoBeans = usesEspressoBeans;
        this.supportsMilk = supportsMilk;
        this.defaultMilk = defaultMilk;
        this.defaultStrength = defaultStrength;
        this.defaultTemperature = defaultTemperature;
        this.baseIngredients = new LinkedHashMap<>(baseIngredients);
        this.intrinsicAllergens = intrinsicAllergens.isEmpty()
                ? EnumSet.noneOf(Allergen.class)
                : EnumSet.copyOf(intrinsicAllergens);
    }

    /**
     * Purpose: Returns the unique beverage ID.
     *
     * @return Expected output: beverage ID string.
     */
    public String getId() {
        return id;
    }

    /**
     * Purpose: Returns the beverage display name.
     *
     * @return Expected output: beverage name string.
     */
    public String getName() {
        return name;
    }

    /**
     * Purpose: Returns the menu category of this beverage.
     *
     * @return Expected output: BeverageCategory enum value.
     */
    public BeverageCategory getCategory() {
        return category;
    }

    /**
     * Purpose: Returns the short beverage description.
     *
     * @return Expected output: description string.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Purpose: Returns the base price before customization surcharges.
     *
     * @return Expected output: base price in EUR.
     */
    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Purpose: Returns the base calorie count excluding selected milk and syrup.
     *
     * @return Expected output: integer base calories.
     */
    public int getBaseCalories() {
        return baseCalories;
    }

    /**
     * Purpose: Returns the base sugar grams excluding syrup shots.
     *
     * @return Expected output: integer sugar grams.
     */
    public int getBaseSugarGrams() {
        return baseSugarGrams;
    }

    /**
     * Purpose: Indicates whether this drink requires espresso coffee beans.
     *
     * @return Expected output: true if espresso-based; false for pure cocoa/non-coffee.
     */
    public boolean isUsesEspressoBeans() {
        return usesEspressoBeans;
    }

    /**
     * Purpose: Indicates whether milk customization applies to this drink.
     *
     * @return Expected output: true if milk can be added or substituted.
     */
    public boolean isSupportsMilk() {
        return supportsMilk;
    }

    /**
     * Purpose: Returns the default milk type for this drink.
     *
     * @return Expected output: default MilkType enum.
     */
    public MilkType getDefaultMilk() {
        return defaultMilk;
    }

    /**
     * Purpose: Returns the default coffee strength for this drink.
     *
     * @return Expected output: default CoffeeStrength enum.
     */
    public CoffeeStrength getDefaultStrength() {
        return defaultStrength;
    }

    /**
     * Purpose: Returns the default serving temperature for this drink.
     *
     * @return Expected output: default Temperature enum.
     */
    public Temperature getDefaultTemperature() {
        return defaultTemperature;
    }

    /**
     * Purpose: Returns an unmodifiable view of base ingredient quantities required per serving.
     *
     * @return Expected output: map of ingredient ID to required unit count.
     */
    public Map<String, Integer> getBaseIngredients() {
        return Collections.unmodifiableMap(baseIngredients);
    }

    /**
     * Purpose: Returns an unmodifiable set of allergens inherent to the base beverage itself.
     *
     * @return Expected output: set of Allergen values.
     */
    public Set<Allergen> getIntrinsicAllergens() {
        return Collections.unmodifiableSet(intrinsicAllergens);
    }

    /**
     * Purpose: Creates a default BeverageCustomization matching this beverage's standard recipe.
     *
     * @return Expected output: new BeverageCustomization instance initialized to defaults.
     */
    public BeverageCustomization createDefaultCustomization() {
        return new BeverageCustomization(defaultMilk, defaultStrength, defaultTemperature, SyrupType.NONE, 0);
    }
}
