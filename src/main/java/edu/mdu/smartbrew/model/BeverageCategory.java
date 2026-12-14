package edu.mdu.smartbrew.model;

/**
 * Enumerates menu categories available on the SmartBrew AI touchscreen interface.
 */
public enum BeverageCategory {
    ESPRESSO("Espresso & Classics"),
    MILK_BASED("Milk-Based Lattes"),
    CHOCOLATE("Cocoa & Mocha"),
    COLD_BREW("Iced & Cold Brew");

    private final String displayName;

    /**
     * Purpose: Initializes a beverage category with a user-facing title.
     *
     * @param displayName Expected input: category title shown in the menu browser.
     */
    BeverageCategory(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Retrieves the display title of this beverage category.
     *
     * @return Expected output: formatted category name string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
