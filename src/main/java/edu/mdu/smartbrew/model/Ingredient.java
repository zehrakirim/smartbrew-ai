package edu.mdu.smartbrew.model;

/**
 * Models a consumable machine ingredient with current quantity, maximum capacity,
 * minimum operational threshold, and measurement unit.
 */
public class Ingredient {
    private final String id;
    private final String name;
    private final String unit;
    private final int maxCapacity;
    private final int minThreshold;
    private int currentAmount;

    /**
     * Purpose: Initializes an Ingredient stock tracker at full capacity.
     *
     * @param id           Expected input: unique ingredient identifier key.
     * @param name         Expected input: human-readable ingredient name.
     * @param unit         Expected input: measurement unit (e.g., "g", "ml", "shots", "pcs").
     * @param maxCapacity  Expected input: maximum hopper/tank capacity (> 0).
     * @param minThreshold Expected input: minimum safe threshold below which drinks are disabled.
     */
    public Ingredient(String id, String name, String unit, int maxCapacity, int minThreshold) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.maxCapacity = maxCapacity;
        this.minThreshold = minThreshold;
        this.currentAmount = maxCapacity;
    }

    /**
     * Purpose: Returns the unique ingredient identifier.
     *
     * @return Expected output: ingredient ID string.
     */
    public String getId() {
        return id;
    }

    /**
     * Purpose: Returns the human-readable ingredient name.
     *
     * @return Expected output: ingredient name string.
     */
    public String getName() {
        return name;
    }

    /**
     * Purpose: Returns the measurement unit for this ingredient.
     *
     * @return Expected output: unit string (e.g., "ml").
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Purpose: Returns the maximum capacity of this ingredient container.
     *
     * @return Expected output: integer max capacity.
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Purpose: Returns the minimum threshold required to keep dependent drinks enabled.
     *
     * @return Expected output: integer minimum threshold.
     */
    public int getMinThreshold() {
        return minThreshold;
    }

    /**
     * Purpose: Returns the currently remaining ingredient quantity.
     *
     * @return Expected output: current remaining amount.
     */
    public int getCurrentAmount() {
        return currentAmount;
    }

    /**
     * Purpose: Sets the current ingredient quantity, clamped between 0 and maxCapacity.
     *
     * @param amount Expected input: desired ingredient quantity.
     */
    public void setCurrentAmount(int amount) {
        this.currentAmount = Math.max(0, Math.min(maxCapacity, amount));
    }

    /**
     * Purpose: Checks whether the ingredient is depleted or strictly below the minimum threshold.
     *
     * @return Expected output: true if currentAmount is below minThreshold or <= 0; false otherwise.
     */
    public boolean isBelowThreshold() {
        return currentAmount < minThreshold || currentAmount <= 0;
    }

    /**
     * Purpose: Checks whether at least the requested quantity is available without dropping below zero.
     *
     * @param requiredAmount Expected input: quantity needed for one beverage preparation.
     * @return Expected output: true if currentAmount >= requiredAmount and above threshold.
     */
    public boolean hasEnough(int requiredAmount) {
        return !isBelowThreshold() && currentAmount >= requiredAmount;
    }

    /**
     * Purpose: Consumes a specified quantity from the ingredient stock.
     *
     * @param amount Expected input: non-negative quantity to deduct.
     */
    public void consume(int amount) {
        this.currentAmount = Math.max(0, this.currentAmount - Math.max(0, amount));
    }

    /**
     * Purpose: Resets the ingredient counter back to 100% maximum capacity after technician refill.
     */
    public void refillToMax() {
        this.currentAmount = this.maxCapacity;
    }
}
