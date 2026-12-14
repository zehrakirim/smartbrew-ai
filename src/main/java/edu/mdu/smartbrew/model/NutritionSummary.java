package edu.mdu.smartbrew.model;

/**
 * Holds calculated nutritional totals and price for a customized beverage.
 */
public class NutritionSummary {
    private final double totalPrice;
    private final int calories;
    private final int caffeineMg;
    private final int sugarGrams;

    /**
     * Purpose: Constructs an immutable NutritionSummary for a configured beverage.
     *
     * @param totalPrice Expected input: calculated total price in EUR.
     * @param calories   Expected input: total kilocalories.
     * @param caffeineMg Expected input: total caffeine in milligrams.
     * @param sugarGrams Expected input: total sugar in grams.
     */
    public NutritionSummary(double totalPrice, int calories, int caffeineMg, int sugarGrams) {
        this.totalPrice = totalPrice;
        this.calories = calories;
        this.caffeineMg = caffeineMg;
        this.sugarGrams = sugarGrams;
    }

    /**
     * Purpose: Returns the total calculated beverage price.
     *
     * @return Expected output: price in EUR.
     */
    public double getTotalPrice() {
        return totalPrice;
    }

    /**
     * Purpose: Returns total calories for the customized drink.
     *
     * @return Expected output: integer kilocalories.
     */
    public int getCalories() {
        return calories;
    }

    /**
     * Purpose: Returns total caffeine content.
     *
     * @return Expected output: integer milligrams of caffeine.
     */
    public int getCaffeineMg() {
        return caffeineMg;
    }

    /**
     * Purpose: Returns total sugar content.
     *
     * @return Expected output: integer grams of sugar.
     */
    public int getSugarGrams() {
        return sugarGrams;
    }
}
