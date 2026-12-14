package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.DiagnosticEvent;
import edu.mdu.smartbrew.model.Ingredient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages machine ingredient counters, minimum threshold checks, liquid/coffee-ground waste
 * bin monitoring with overflow safety halts, and real-time diagnostic event logging.
 */
public class InventoryAndMaintenanceService {
    public static final int LIQUID_WASTE_CAPACITY_ML = 2000;
    public static final int COFFEE_GROUNDS_CAPACITY_G = 500;
    public static final double BIN_WARNING_RATIO = 0.80;

    private final Map<String, Ingredient> ingredients = new LinkedHashMap<>();
    private final List<DiagnosticEvent> diagnosticLogs = new ArrayList<>();
    private int liquidWasteMl = 350;
    private int coffeeGroundsGrams = 90;
    private boolean criticalHardwareFault = false;
    private String activeFaultMessage = "";

    /**
     * Purpose: Initializes all machine ingredient containers at full capacity and records startup.
     */
    public InventoryAndMaintenanceService() {
        registerIngredient(new Ingredient("COFFEE_BEANS", "Arabica Coffee Beans", "g", 1000, 40));
        registerIngredient(new Ingredient("WATER", "Filtered Water", "ml", 5000, 300));
        registerIngredient(new Ingredient("WHOLE_MILK", "Whole Dairy Milk", "ml", 2000, 180));
        registerIngredient(new Ingredient("OAT_MILK", "Oat Milk", "ml", 1500, 180));
        registerIngredient(new Ingredient("ALMOND_MILK", "Almond Milk", "ml", 1500, 180));
        registerIngredient(new Ingredient("SOY_MILK", "Soy Milk", "ml", 1500, 180));
        registerIngredient(new Ingredient("COCOA_POWDER", "Organic Cocoa Powder", "g", 600, 30));
        registerIngredient(new Ingredient("SYRUP_VANILLA", "Vanilla Syrup", "shots", 40, 2));
        registerIngredient(new Ingredient("SYRUP_CARAMEL", "Caramel Syrup", "shots", 40, 2));
        registerIngredient(new Ingredient("SYRUP_HAZELNUT", "Hazelnut Syrup", "shots", 40, 2));
        registerIngredient(new Ingredient("CUPS", "Biodegradable Cups", "pcs", 100, 3));
        recordEvent("SYS_BOOT", "INFO", "SmartBrew AI hardware self-check passed.");
    }

    /**
     * Purpose: Adds an ingredient container definition to the internal stock map.
     *
     * @param ingredient Expected input: Ingredient object to track.
     */
    private void registerIngredient(Ingredient ingredient) {
        ingredients.put(ingredient.getId(), ingredient);
    }

    /**
     * Purpose: Returns an unmodifiable collection of all tracked machine ingredients.
     *
     * @return Expected output: collection of Ingredient objects in display order.
     */
    public Collection<Ingredient> getAllIngredients() {
        return Collections.unmodifiableCollection(ingredients.values());
    }

    /**
     * Purpose: Retrieves a single ingredient by its unique ID.
     *
     * @param ingredientId Expected input: ingredient key (e.g., "WHOLE_MILK").
     * @return Expected output: matching Ingredient object, or null if not found.
     */
    public Ingredient getIngredient(String ingredientId) {
        return ingredients.get(ingredientId);
    }

    /**
     * Purpose: Computes the total ingredient quantities required to prepare a customized beverage.
     *
     * @param beverage      Expected input: base Beverage definition.
     * @param customization Expected input: applied BeverageCustomization settings.
     * @return Expected output: map of ingredient IDs to required consumption units.
     */
    public Map<String, Integer> getRequiredIngredients(Beverage beverage, BeverageCustomization customization) {
        Map<String, Integer> required = new LinkedHashMap<>(beverage.getBaseIngredients());
        if (beverage.isUsesEspressoBeans()) {
            required.put("COFFEE_BEANS", customization.getCoffeeStrength().getBeanGrams());
        }
        if (beverage.isSupportsMilk() && customization.getMilkType().getIngredientId() != null) {
            required.merge(customization.getMilkType().getIngredientId(), 150, Integer::sum);
        }
        if (customization.getSyrupType().getIngredientId() != null && customization.getSyrupShots() > 0) {
            required.merge(customization.getSyrupType().getIngredientId(),
                    customization.getSyrupShots(), Integer::sum);
        }
        required.putIfAbsent("CUPS", 1);
        return required;
    }

    /**
     * Purpose: Checks whether a beverage with its current customization can be brewed right now.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: true if machine is not halted and all ingredients exceed thresholds.
     */
    public boolean isAvailable(Beverage beverage, BeverageCustomization customization) {
        return !isMachineHalted() && getMissingIngredients(beverage, customization).isEmpty();
    }

    /**
     * Purpose: Lists ingredient names that are depleted or below threshold for a given configuration.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: list of missing or low-threshold ingredient names.
     */
    public List<String> getMissingIngredients(Beverage beverage, BeverageCustomization customization) {
        List<String> missing = new ArrayList<>();
        Map<String, Integer> required = getRequiredIngredients(beverage, customization);
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            Ingredient stock = ingredients.get(entry.getKey());
            if (stock == null || !stock.hasEnough(entry.getValue())) {
                missing.add(stock != null ? stock.getName() : entry.getKey());
            }
        }
        return missing;
    }

    /**
     * Purpose: Deducts consumed ingredients, updates liquid waste and coffee grounds bins,
     * and checks threshold/overflow alerts after a successful order.
     *
     * @param beverage      Expected input: brewed Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     */
    public void deductForOrder(Beverage beverage, BeverageCustomization customization) {
        Map<String, Integer> required = getRequiredIngredients(beverage, customization);
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            Ingredient stock = ingredients.get(entry.getKey());
            if (stock != null) {
                stock.consume(entry.getValue());
                if (stock.isBelowThreshold()) {
                    recordEvent("LOW_INGREDIENT", "WARN",
                            "Low Ingredient Threshold: " + stock.getName()
                                    + " (" + stock.getCurrentAmount() + " " + stock.getUnit() + " left)");
                }
            }
        }
        liquidWasteMl = Math.min(LIQUID_WASTE_CAPACITY_ML, liquidWasteMl + 45);
        if (beverage.isUsesEspressoBeans()) {
            coffeeGroundsGrams = Math.min(COFFEE_GROUNDS_CAPACITY_G,
                    coffeeGroundsGrams + customization.getCoffeeStrength().getBeanGrams());
        }
        evaluateBinThresholds();
    }

    /**
     * Purpose: Sets an ingredient quantity directly (useful for testing or simulation).
     *
     * @param ingredientId Expected input: ingredient ID to modify.
     * @param amount       Expected input: new stock amount.
     * @return Expected output: true if ingredient exists and was updated; false otherwise.
     */
    public boolean setIngredientAmount(String ingredientId, int amount) {
        Ingredient stock = ingredients.get(ingredientId);
        if (stock == null) {
            return false;
        }
        stock.setCurrentAmount(amount);
        if (stock.isBelowThreshold()) {
            recordEvent("LOW_INGREDIENT", "WARN",
                    "Low Ingredient Threshold: " + stock.getName()
                            + " set to " + stock.getCurrentAmount() + " " + stock.getUnit());
        }
        return true;
    }

    /**
     * Purpose: Registers a technician refill for one ingredient and resets it to 100% capacity.
     *
     * @param ingredientId Expected input: ingredient ID to refill.
     * @return Expected output: true if refilled successfully; false if ID is unknown.
     */
    public boolean refillIngredient(String ingredientId) {
        Ingredient stock = ingredients.get(ingredientId);
        if (stock == null) {
            return false;
        }
        stock.refillToMax();
        recordEvent("REFILL", "INFO",
                "Technician refilled " + stock.getName() + " to max capacity ("
                        + stock.getMaxCapacity() + " " + stock.getUnit() + ").");
        return true;
    }

    /**
     * Purpose: Resets all ingredient containers to maximum capacity in a single maintenance step.
     */
    public void refillAllIngredients() {
        for (Ingredient stock : ingredients.values()) {
            stock.refillToMax();
        }
        recordEvent("REFILL_ALL", "INFO", "All ingredient counters reset to 100% capacity.");
    }

    /**
     * Purpose: Simulates waste and coffee-ground bin accumulation for demonstration or testing.
     *
     * @param newLiquidWasteMl    Expected input: simulated liquid waste volume in ml.
     * @param newCoffeeGroundsG   Expected input: simulated coffee grounds weight in grams.
     */
    public void simulateBinLevels(int newLiquidWasteMl, int newCoffeeGroundsG) {
        this.liquidWasteMl = Math.max(0, Math.min(LIQUID_WASTE_CAPACITY_ML, newLiquidWasteMl));
        this.coffeeGroundsGrams = Math.max(0, Math.min(COFFEE_GROUNDS_CAPACITY_G, newCoffeeGroundsG));
        evaluateBinThresholds();
    }

    /**
     * Purpose: Empties both liquid waste and coffee-ground bins back to zero and resolves bin alerts.
     */
    public void emptyWasteAndGroundBins() {
        this.liquidWasteMl = 0;
        this.coffeeGroundsGrams = 0;
        for (DiagnosticEvent event : diagnosticLogs) {
            if ("BIN_WARN".equals(event.getCode()) || "BIN_OVERFLOW".equals(event.getCode())) {
                event.resolve();
            }
        }
        recordEvent("BIN_EMPTY", "INFO", "Technician emptied liquid waste and coffee-ground bins.");
    }

    /**
     * Purpose: Evaluates current bin fill ratios and emits warning or overflow halt events.
     */
    private void evaluateBinThresholds() {
        if (liquidWasteMl >= LIQUID_WASTE_CAPACITY_ML) {
            recordEvent("BIN_OVERFLOW", "CRITICAL",
                    "Liquid Waste Bin OVERFLOW (100%). Machine halted until emptied.");
        } else if (liquidWasteMl >= LIQUID_WASTE_CAPACITY_ML * BIN_WARNING_RATIO) {
            recordEvent("BIN_WARN", "WARN",
                    "Liquid Waste Bin nearly full (" + liquidWasteMl + "/" + LIQUID_WASTE_CAPACITY_ML + " ml).");
        }

        if (coffeeGroundsGrams >= COFFEE_GROUNDS_CAPACITY_G) {
            recordEvent("BIN_OVERFLOW", "CRITICAL",
                    "Coffee-Ground Bin OVERFLOW (100%). Machine halted until emptied.");
        } else if (coffeeGroundsGrams >= COFFEE_GROUNDS_CAPACITY_G * BIN_WARNING_RATIO) {
            recordEvent("BIN_WARN", "WARN",
                    "Coffee-Ground Bin nearly full (" + coffeeGroundsGrams + "/" + COFFEE_GROUNDS_CAPACITY_G + " g).");
        }
    }

    /**
     * Purpose: Triggers a simulated hardware fault alert on the admin dashboard and diagnostic log.
     *
     * @param code    Expected input: fault code (e.g., "ERR_GRINDER").
     * @param message Expected input: human-readable fault message (e.g., "Grinder Jammed").
     */
    public void triggerFault(String code, String message) {
        this.criticalHardwareFault = true;
        this.activeFaultMessage = message;
        recordEvent(code, "CRITICAL", message);
    }

    /**
     * Purpose: Clears active hardware faults after technician inspection and resolves fault logs.
     */
    public void clearAllFaults() {
        this.criticalHardwareFault = false;
        this.activeFaultMessage = "";
        for (DiagnosticEvent event : diagnosticLogs) {
            if ("CRITICAL".equals(event.getSeverity())) {
                event.resolve();
            }
        }
        recordEvent("FAULT_CLEARED", "INFO", "Technician cleared hardware faults.");
    }

    /**
     * Purpose: Checks whether beverage dispensing must be halted due to bin overflow or hardware fault.
     *
     * @return Expected output: true if machine is halted; false if safe to brew.
     */
    public boolean isMachineHalted() {
        return criticalHardwareFault
                || liquidWasteMl >= LIQUID_WASTE_CAPACITY_ML
                || coffeeGroundsGrams >= COFFEE_GROUNDS_CAPACITY_G;
    }

    /**
     * Purpose: Explains why the machine is currently halted, if applicable.
     *
     * @return Expected output: reason string, or empty string when operational.
     */
    public String getHaltReason() {
        if (criticalHardwareFault) {
            return "Hardware Fault: " + activeFaultMessage;
        }
        if (liquidWasteMl >= LIQUID_WASTE_CAPACITY_ML) {
            return "Liquid Waste Bin Overflow (" + liquidWasteMl + "/" + LIQUID_WASTE_CAPACITY_ML + " ml)";
        }
        if (coffeeGroundsGrams >= COFFEE_GROUNDS_CAPACITY_G) {
            return "Coffee-Ground Bin Overflow (" + coffeeGroundsGrams + "/" + COFFEE_GROUNDS_CAPACITY_G + " g)";
        }
        return "";
    }

    /**
     * Purpose: Checks whether either waste or coffee-ground bin has reached the 80% warning threshold.
     *
     * @return Expected output: true if either bin is >= 80% full; false otherwise.
     */
    public boolean isWasteWarningActive() {
        return liquidWasteMl >= LIQUID_WASTE_CAPACITY_ML * BIN_WARNING_RATIO
                || coffeeGroundsGrams >= COFFEE_GROUNDS_CAPACITY_G * BIN_WARNING_RATIO;
    }

    /**
     * Purpose: Appends a new diagnostic event to the remote-diagnostics event log.
     *
     * @param code     Expected input: event identifier code.
     * @param severity Expected input: severity string ("INFO", "WARN", "CRITICAL").
     * @param message  Expected input: descriptive diagnostic text.
     */
    public final void recordEvent(String code, String severity, String message) {
        diagnosticLogs.add(new DiagnosticEvent(code, severity, message));
    }

    /**
     * Purpose: Returns an unmodifiable view of all recorded diagnostic events.
     *
     * @return Expected output: list of DiagnosticEvent entries in chronological order.
     */
    public List<DiagnosticEvent> getDiagnosticLogs() {
        return Collections.unmodifiableList(diagnosticLogs);
    }

    /**
     * Purpose: Returns current liquid waste level in milliliters.
     *
     * @return Expected output: current liquid waste in ml.
     */
    public int getLiquidWasteMl() {
        return liquidWasteMl;
    }

    /**
     * Purpose: Returns current coffee-ground bin fill in grams.
     *
     * @return Expected output: current coffee grounds in grams.
     */
    public int getCoffeeGroundsGrams() {
        return coffeeGroundsGrams;
    }
}
