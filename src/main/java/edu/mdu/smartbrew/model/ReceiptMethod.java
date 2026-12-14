package edu.mdu.smartbrew.model;

/**
 * Defines receipt delivery options available after successful payment.
 */
public enum ReceiptMethod {
    QR_CODE("On-Screen QR Code"),
    EMAIL("Email Receipt"),
    NONE("No Receipt");

    private final String displayName;

    /**
     * Purpose: Constructs a ReceiptMethod constant with its UI label.
     *
     * @param displayName Expected input: display label for receipt option.
     */
    ReceiptMethod(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Purpose: Returns the display label of this receipt option.
     *
     * @return Expected output: receipt option label string.
     */
    public String getDisplayName() {
        return displayName;
    }
}
