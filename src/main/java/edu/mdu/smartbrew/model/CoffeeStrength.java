package edu.mdu.smartbrew.model;

/**
 * Defines coffee strength levels controlling espresso bean dosage, caffeine, and surcharge.
 */
public enum CoffeeStrength {
    MILD("Mild (1x Light)", 0.00, 12, 65),
    MEDIUM("Medium (Standard)", 0.00, 18, 95),
    STRONG("Strong (Double)", 0.50, 26, 150),
    EXTRA_SHOT("Extra Shot (Triple Kick)", 0.90, 34, 210);

    private final String displayName;
    private final double extraCost;
    private final int beanGrams;
    private final int caffeineMg;

    /**
     * Purpose: Constructs a CoffeeStrength preset with bean consumption and caffeine metrics.
     *
     * @param displayName Expected input: display label for the strength preset.
     * @param extraCost   Expected input: surcharge in EUR.
     * @param beanGrams   Expected input: grams of coffee beans consumed per brew.
     * @param caffeineMg  Expected input: total caffeine in milligrams.
     */
    CoffeeStrength(String displayName, double extraCost, int beanGrams, int caffeineMg) {
        this.displayName = displayName;
        this.extraCost = extraCost;
        this.beanGrams = beanGrams;
        this.caffeineMg = caffeineMg;
    }

    /**
     * Purpose: Returns the human-readable strength label.
     *
     * @return Expected output: strength label string.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Purpose: Returns the additional price for this strength level.
     *
     * @return Expected output: price surcharge in EUR.
     */
    public double getExtraCost() {
        return extraCost;
    }

    /**
     * Purpose: Returns the coffee bean mass required for this strength.
     *
     * @return Expected output: required grams of coffee beans.
     */
    public int getBeanGrams() {
        return beanGrams;
    }

    /**
     * Purpose: Returns the caffeine content provided by this strength level.
     *
     * @return Expected output: caffeine amount in milligrams.
     */
    public int getCaffeineMg() {
        return caffeineMg;
    }
}
