package edu.mdu.smartbrew.model;

/**
 * Defines supported payment methods and whether each requires live network access.
 */
public enum PaymentMethod {
    EMV_CARD("Credit/Debit Card (EMV / Contactless)", false),
    APPLE_PAY("Apple Pay (Digital Wallet)", true),
    GOOGLE_PAY("Google Pay (Digital Wallet)", true),
    PREPAID_EMPLOYEE_CARD("Prepaid Employee Card", false);

    private final String displayName;
    private final boolean requiresLiveNetwork;

    /**
     * Purpose: Constructs a PaymentMethod with display text and online gateway requirement.
     *
     * @param displayName         Expected input: user-facing payment method label.
     * @param requiresLiveNetwork Expected input: true if live internet is strictly required.
     */
    PaymentMethod(String displayName, boolean requiresLiveNetwork) {
        this.displayName = displayName;
        this.requiresLiveNetwork = requiresLiveNetwork;
    }

    /**
     * Purpose: Returns the display name of the payment method.
     *
     * @return Expected output: payment method label string.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Purpose: Indicates whether this payment method fails when external gateway is offline.
     *
     * @return Expected output: true for online-only digital wallets; false for card/prepaid.
     */
    public boolean isRequiresLiveNetwork() {
        return requiresLiveNetwork;
    }
}
