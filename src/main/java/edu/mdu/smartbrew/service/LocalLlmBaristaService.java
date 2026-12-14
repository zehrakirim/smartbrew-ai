package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;

import java.util.Locale;

/**
 * Modular Local LLM Barista Agent simulation.
 * Translates free-form natural language drink requests into explicit machine customization
 * instructions and can be toggled on or off without disrupting core machine ordering (NFR5).
 */
public class LocalLlmBaristaService {
    private boolean enabled = true;

    /**
     * Purpose: Indicates whether the modular Local LLM Barista agent is currently enabled.
     *
     * @return Expected output: true if active; false if disabled.
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Purpose: Enables or disables the modular Local LLM Barista component.
     *
     * @param enabled Expected input: true to enable NL barista ordering; false to disable.
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Purpose: Parses a free-form natural language beverage prompt into an explicit base beverage
     * and structured machine customization parameters.
     *
     * @param prompt      Expected input: natural language drink request (e.g., "sweet with a kick, low on dairy").
     * @param menuService Expected input: MenuAndCustomizationService for resolving catalog beverages.
     * @return Expected output: LlmDrinkTranslation with base beverage, customization, and reasoning,
     *         or null if the module is disabled or the prompt is blank.
     */
    public LlmDrinkTranslation translateRequest(String prompt, MenuAndCustomizationService menuService) {
        if (!enabled || prompt == null || prompt.isBlank()) {
            return null;
        }
        String text = prompt.toLowerCase(Locale.ROOT);

        // 1. Determine base beverage
        String beverageId = "B2"; // default Caffe Latte
        if (text.contains("mocha")) {
            beverageId = "B6";
        } else if (text.contains("chocolate") || text.contains("cocoa")) {
            beverageId = "B5";
        } else if (text.contains("cold brew")) {
            beverageId = "B7";
        } else if (text.contains("americano")) {
            beverageId = "B4";
        } else if (text.contains("cappuccino")) {
            beverageId = "B3";
        } else if (text.contains("espresso") || (text.contains("black") && !text.contains("milk"))) {
            beverageId = "B1";
        } else if (text.contains("iced") || text.contains("cold")) {
            beverageId = "B8";
        }
        Beverage base = menuService.findBeverageById(beverageId);

        // 2. Determine milk option (handles "low on dairy", "dairy free", "no milk", plant milks)
        MilkType milk = base.getDefaultMilk();
        if (text.contains("no milk") || text.contains("black") || text.contains("without milk")) {
            milk = MilkType.NONE;
        } else if (text.contains("almond")) {
            milk = MilkType.ALMOND_MILK;
        } else if (text.contains("soy")) {
            milk = MilkType.SOY_MILK;
        } else if (text.contains("oat") || text.contains("low on dairy")
                || text.contains("dairy-free") || text.contains("dairy free")
                || text.contains("vegan") || text.contains("plant")) {
            milk = MilkType.OAT_MILK;
        } else if (text.contains("whole milk") || text.contains("dairy")) {
            milk = MilkType.WHOLE_MILK;
        }
        if (!base.isSupportsMilk()) {
            milk = MilkType.NONE;
        }

        // 3. Determine coffee strength ("kick", "strong", "double", "light", "mild")
        CoffeeStrength strength = base.getDefaultStrength();
        if (text.contains("extra shot") || text.contains("triple") || text.contains("huge kick")) {
            strength = CoffeeStrength.EXTRA_SHOT;
        } else if (text.contains("kick") || text.contains("strong") || text.contains("bold")
                || text.contains("double") || text.contains("wake")) {
            strength = CoffeeStrength.STRONG;
        } else if (text.contains("light") || text.contains("mild") || text.contains("gentle")) {
            strength = CoffeeStrength.MILD;
        }

        // 4. Determine temperature
        Temperature temp = base.getDefaultTemperature();
        if (text.contains("iced") || text.contains("cold") || text.contains("chilled")) {
            temp = Temperature.ICED;
        } else if (text.contains("extra hot") || text.contains("piping hot")) {
            temp = Temperature.EXTRA_HOT;
        } else if (text.contains("warm")) {
            temp = Temperature.WARM;
        } else if (text.contains("hot")) {
            temp = Temperature.HOT;
        }

        // 5. Determine syrup flavor and sweetness intensity
        SyrupType syrup = SyrupType.NONE;
        int shots = 0;
        if (text.contains("caramel")) {
            syrup = SyrupType.CARAMEL;
            shots = text.contains("extra sweet") || text.contains("very sweet") ? 2 : 1;
        } else if (text.contains("hazelnut")) {
            syrup = SyrupType.HAZELNUT;
            shots = text.contains("extra sweet") || text.contains("very sweet") ? 2 : 1;
        } else if (text.contains("vanilla") || text.contains("sweet")) {
            syrup = SyrupType.VANILLA;
            shots = text.contains("extra sweet") || text.contains("very sweet") ? 2 : 1;
        }

        BeverageCustomization customization = new BeverageCustomization(milk, strength, temp, syrup, shots);
        String explanation = String.format("Local LLM mapped prompt -> Base: %s | %s",
                base.getName(), customization);
        return new LlmDrinkTranslation(base, customization, explanation);
    }

    /**
     * Structured machine command produced by the Local LLM Barista parser.
     *
     * @param beverage      Expected field: resolved catalog Beverage.
     * @param customization Expected field: explicit BeverageCustomization instructions.
     * @param explanation   Expected field: summary of how natural language mapped to machine options.
     */
    public record LlmDrinkTranslation(Beverage beverage, BeverageCustomization customization,
                                      String explanation) {
    }
}
