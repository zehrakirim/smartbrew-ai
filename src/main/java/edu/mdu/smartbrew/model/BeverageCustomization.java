package edu.mdu.smartbrew.model;

/**
 * Encapsulates real-time customization parameters chosen by the user for a beverage order.
 */
public class BeverageCustomization {
    private MilkType milkType;
    private CoffeeStrength coffeeStrength;
    private Temperature temperature;
    private SyrupType syrupType;
    private int syrupShots;

    /**
     * Purpose: Constructs a BeverageCustomization with explicit parameters.
     *
     * @param milkType       Expected input: selected MilkType option.
     * @param coffeeStrength Expected input: selected CoffeeStrength preset.
     * @param temperature    Expected input: selected Temperature setting.
     * @param syrupType      Expected input: selected SyrupType option.
     * @param syrupShots     Expected input: number of syrup pumps (clamped 0 to 3).
     */
    public BeverageCustomization(MilkType milkType, CoffeeStrength coffeeStrength,
                                 Temperature temperature, SyrupType syrupType, int syrupShots) {
        this.milkType = milkType;
        this.coffeeStrength = coffeeStrength;
        this.temperature = temperature;
        setSyrup(syrupType, syrupShots);
    }

    /**
     * Purpose: Returns the selected milk type.
     *
     * @return Expected output: MilkType enum value.
     */
    public MilkType getMilkType() {
        return milkType;
    }

    /**
     * Purpose: Updates the selected milk type.
     *
     * @param milkType Expected input: new MilkType choice.
     */
    public void setMilkType(MilkType milkType) {
        this.milkType = milkType;
    }

    /**
     * Purpose: Returns the selected coffee strength.
     *
     * @return Expected output: CoffeeStrength enum value.
     */
    public CoffeeStrength getCoffeeStrength() {
        return coffeeStrength;
    }

    /**
     * Purpose: Updates the selected coffee strength.
     *
     * @param coffeeStrength Expected input: new CoffeeStrength preset.
     */
    public void setCoffeeStrength(CoffeeStrength coffeeStrength) {
        this.coffeeStrength = coffeeStrength;
    }

    /**
     * Purpose: Returns the selected serving temperature.
     *
     * @return Expected output: Temperature enum value.
     */
    public Temperature getTemperature() {
        return temperature;
    }

    /**
     * Purpose: Updates the selected serving temperature.
     *
     * @param temperature Expected input: new Temperature setting.
     */
    public void setTemperature(Temperature temperature) {
        this.temperature = temperature;
    }

    /**
     * Purpose: Returns the selected syrup flavor.
     *
     * @return Expected output: SyrupType enum value.
     */
    public SyrupType getSyrupType() {
        return syrupType;
    }

    /**
     * Purpose: Returns the number of syrup shots selected.
     *
     * @return Expected output: integer between 0 and 3.
     */
    public int getSyrupShots() {
        return syrupShots;
    }

    /**
     * Purpose: Sets both the syrup flavor and shot count consistently.
     *
     * @param syrupType  Expected input: SyrupType flavor.
     * @param syrupShots Expected input: number of pumps (clamped 0..3; forced to 0 if SyrupType.NONE).
     */
    public final void setSyrup(SyrupType syrupType, int syrupShots) {
        this.syrupType = syrupType;
        if (syrupType == SyrupType.NONE || syrupShots <= 0) {
            this.syrupShots = 0;
            this.syrupType = SyrupType.NONE;
        } else {
            this.syrupShots = Math.min(3, syrupShots);
        }
    }

    /**
     * Purpose: Creates an independent deep copy of this customization object.
     *
     * @return Expected output: cloned BeverageCustomization instance.
     */
    public BeverageCustomization copy() {
        return new BeverageCustomization(milkType, coffeeStrength, temperature, syrupType, syrupShots);
    }

    /**
     * Purpose: Formats customization details into a single readable summary string.
     *
     * @return Expected output: formatted customization description.
     */
    @Override
    public String toString() {
        String syrupText = syrupType == SyrupType.NONE
                ? "No Syrup"
                : syrupShots + "x " + syrupType.getDisplayName();
        return String.format("%s | %s | %s | %s",
                milkType.getDisplayName(),
                coffeeStrength.getDisplayName(),
                temperature.getDisplayName(),
                syrupText);
    }
}
