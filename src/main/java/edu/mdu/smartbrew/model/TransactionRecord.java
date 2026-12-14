package edu.mdu.smartbrew.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable audit record of a completed beverage purchase, including customization parameters,
 * payment details, offline-sync state, and receipt choice.
 */
public class TransactionRecord {
    private final String transactionId;
    private final String username;
    private final String beverageId;
    private final String beverageName;
    private final BeverageCustomization customization;
    private final double totalPrice;
    private final PaymentMethod paymentMethod;
    private final boolean offlineQueued;
    private boolean synced;
    private final ReceiptMethod receiptMethod;
    private final String receiptTarget;
    private final LocalDateTime timestamp;

    /**
     * Purpose: Constructs a TransactionRecord capturing full order and payment metadata.
     *
     * @param transactionId Expected input: unique transaction identifier.
     * @param username      Expected input: buyer's username or "Guest".
     * @param beverageId    Expected input: ordered catalog beverage ID.
     * @param beverageName  Expected input: ordered beverage display name.
     * @param customization Expected input: applied BeverageCustomization snapshot.
     * @param totalPrice    Expected input: final charged amount in EUR.
     * @param paymentMethod Expected input: PaymentMethod used.
     * @param offlineQueued Expected input: true if authorized offline awaiting sync.
     * @param receiptMethod Expected input: chosen ReceiptMethod.
     * @param receiptTarget Expected input: QR payload or target email address.
     */
    public TransactionRecord(String transactionId, String username, String beverageId, String beverageName,
                             BeverageCustomization customization, double totalPrice,
                             PaymentMethod paymentMethod, boolean offlineQueued,
                             ReceiptMethod receiptMethod, String receiptTarget) {
        this.transactionId = transactionId;
        this.username = username;
        this.beverageId = beverageId;
        this.beverageName = beverageName;
        this.customization = customization.copy();
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod;
        this.offlineQueued = offlineQueued;
        this.synced = !offlineQueued;
        this.receiptMethod = receiptMethod;
        this.receiptTarget = receiptTarget;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Purpose: Returns the unique transaction ID.
     *
     * @return Expected output: transaction ID string.
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Purpose: Returns the username associated with this transaction.
     *
     * @return Expected output: username or "Guest".
     */
    public String getUsername() {
        return username;
    }

    /**
     * Purpose: Returns the catalog ID of the ordered beverage.
     *
     * @return Expected output: beverage ID string.
     */
    public String getBeverageId() {
        return beverageId;
    }

    /**
     * Purpose: Returns the ordered beverage display name.
     *
     * @return Expected output: beverage name string.
     */
    public String getBeverageName() {
        return beverageName;
    }

    /**
     * Purpose: Returns a copy of the customization parameters recorded with this order.
     *
     * @return Expected output: BeverageCustomization snapshot.
     */
    public BeverageCustomization getCustomization() {
        return customization.copy();
    }

    /**
     * Purpose: Returns the total price paid in EUR.
     *
     * @return Expected output: formatted double total price.
     */
    public double getTotalPrice() {
        return totalPrice;
    }

    /**
     * Purpose: Returns the payment method used for this transaction.
     *
     * @return Expected output: PaymentMethod enum.
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Purpose: Indicates whether this transaction originated in offline fallback mode.
     *
     * @return Expected output: true if queued offline; false if processed live.
     */
    public boolean isOfflineQueued() {
        return offlineQueued;
    }

    /**
     * Purpose: Indicates whether this transaction has been synced with the payment server.
     *
     * @return Expected output: true if settled/synced; false if pending sync.
     */
    public boolean isSynced() {
        return synced;
    }

    /**
     * Purpose: Marks a previously offline-queued transaction as synced once network returns.
     */
    public void markSynced() {
        this.synced = true;
    }

    /**
     * Purpose: Returns the receipt delivery method chosen by the customer.
     *
     * @return Expected output: ReceiptMethod enum.
     */
    public ReceiptMethod getReceiptMethod() {
        return receiptMethod;
    }

    /**
     * Purpose: Returns the receipt destination (email address or QR reference).
     *
     * @return Expected output: receipt target string.
     */
    public String getReceiptTarget() {
        return receiptTarget;
    }

    /**
     * Purpose: Formats the transaction into a concise human-readable line for order history.
     *
     * @return Expected output: single-line summary string.
     */
    public String formatSummary() {
        String syncLabel = synced ? "SETTLED" : "OFFLINE-QUEUED";
        return String.format("[%s] %s | %s (%s) | EUR %.2f | %s [%s]",
                timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                transactionId, beverageName, customization, totalPrice,
                paymentMethod.getDisplayName(), syncLabel);
    }
}
