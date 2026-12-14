package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.PaymentMethod;
import edu.mdu.smartbrew.model.ReceiptMethod;
import edu.mdu.smartbrew.model.TransactionRecord;
import edu.mdu.smartbrew.model.UserProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Processes multi-method payments with offline fallback queuing, records completed transactions,
 * and generates digital receipts via ASCII QR code or simulated email dispatch.
 */
public class PaymentAndReceiptService {
    private final List<TransactionRecord> allTransactions = new ArrayList<>();
    private final List<String> simulatedEmailInbox = new ArrayList<>();
    private final InventoryAndMaintenanceService maintenanceService;
    private int nextTxSeq = 1001;

    /**
     * Purpose: Constructs PaymentAndReceiptService wired to diagnostic logging.
     *
     * @param maintenanceService Expected input: InventoryAndMaintenanceService for recording events.
     */
    public PaymentAndReceiptService(InventoryAndMaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    /**
     * Purpose: Authorizes payment, deducts machine inventory, records the transaction,
     * and generates the requested receipt. Supports graceful offline fallback for card/prepaid.
     *
     * @param user          Expected input: logged-in UserProfile, or null for guest checkout.
     * @param beverage      Expected input: ordered catalog Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @param totalPrice    Expected input: calculated order price in EUR.
     * @param method        Expected input: selected PaymentMethod.
     * @param receiptMethod Expected input: chosen ReceiptMethod (QR_CODE, EMAIL, or NONE).
     * @param customEmail   Expected input: email address if EMAIL receipt chosen (optional if user logged in).
     * @param networkOnline Expected input: true if payment gateways are reachable; false if offline.
     * @return Expected output: CheckoutOutcome describing approval/decline, transaction, and receipt text.
     */
    public CheckoutOutcome processCheckout(UserProfile user, Beverage beverage,
                                           BeverageCustomization customization, double totalPrice,
                                           PaymentMethod method, ReceiptMethod receiptMethod,
                                           String customEmail, boolean networkOnline) {
        if (maintenanceService.isMachineHalted()) {
            return new CheckoutOutcome(false, null, "",
                    "Machine halted: " + maintenanceService.getHaltReason());
        }
        if (!maintenanceService.isAvailable(beverage, customization)) {
            return new CheckoutOutcome(false, null, "",
                    "Selected ingredients are depleted or below threshold.");
        }

        // Offline network handling (NFR2)
        if (!networkOnline && method.isRequiresLiveNetwork()) {
            maintenanceService.recordEvent("PAY_OFFLINE_REJECT", "WARN",
                    method.getDisplayName() + " unavailable while network is offline.");
            return new CheckoutOutcome(false, null, "",
                    method.getDisplayName() + " requires live network. Use EMV Card or Prepaid Employee Card.");
        }

        if (method == PaymentMethod.PREPAID_EMPLOYEE_CARD) {
            if (user == null) {
                return new CheckoutOutcome(false, null, "",
                        "Prepaid Employee Card requires logging in to an employee profile.");
            }
            if (!user.deductPrepaid(totalPrice)) {
                return new CheckoutOutcome(false, null, "",
                        String.format("Insufficient prepaid balance (EUR %.2f available).", user.getPrepaidBalance()));
            }
        }

        boolean offlineQueued = !networkOnline;
        String txId = "TX-" + (nextTxSeq++);
        String username = user != null ? user.getUsername() : "Guest";
        String target = resolveReceiptTarget(user, receiptMethod, customEmail, txId, beverage.getName(), totalPrice);

        TransactionRecord record = new TransactionRecord(
                txId, username, beverage.getId(), beverage.getName(),
                customization, totalPrice, method, offlineQueued, receiptMethod, target);

        maintenanceService.deductForOrder(beverage, customization);
        allTransactions.add(record);
        if (user != null) {
            user.addTransaction(record);
        }

        if (offlineQueued) {
            maintenanceService.recordEvent("OFFLINE_TX", "WARN",
                    "Stored offline transaction " + txId + " (" + method.getDisplayName() + ") for later sync.");
        }

        String receiptOutput = buildReceiptOutput(record, networkOnline);
        String msg = offlineQueued
                ? "Payment authorized in OFFLINE FALLBACK mode (" + txId + ")."
                : "Payment approved (" + txId + ").";
        return new CheckoutOutcome(true, record, receiptOutput, msg);
    }

    /**
     * Purpose: Syncs all previously offline-queued transactions once network connectivity is restored.
     *
     * @param networkOnline Expected input: true if machine is currently online.
     * @return Expected output: count of transactions newly marked as synced.
     */
    public int syncOfflineTransactions(boolean networkOnline) {
        if (!networkOnline) {
            return 0;
        }
        int syncedCount = 0;
        for (TransactionRecord tx : allTransactions) {
            if (!tx.isSynced()) {
                tx.markSynced();
                syncedCount++;
            }
        }
        if (syncedCount > 0) {
            maintenanceService.recordEvent("OFFLINE_SYNC", "INFO",
                    "Synced " + syncedCount + " offline-queued transaction(s) with payment gateway.");
        }
        return syncedCount;
    }

    /**
     * Purpose: Resolves the receipt destination string (email address or QR payload).
     *
     * @param user          Expected input: UserProfile or null.
     * @param receiptMethod Expected input: selected ReceiptMethod.
     * @param customEmail   Expected input: manually entered email address, if any.
     * @param txId          Expected input: transaction ID.
     * @param drinkName     Expected input: beverage name.
     * @param totalPrice    Expected input: total EUR amount.
     * @return Expected output: receipt target string or QR payload URI.
     */
    private String resolveReceiptTarget(UserProfile user, ReceiptMethod receiptMethod, String customEmail,
                                        String txId, String drinkName, double totalPrice) {
        if (receiptMethod == ReceiptMethod.EMAIL) {
            if (customEmail != null && !customEmail.isBlank()) {
                return customEmail.trim();
            }
            return (user != null && !user.getEmail().isBlank()) ? user.getEmail() : "guest@smartbrew.local";
        }
        if (receiptMethod == ReceiptMethod.QR_CODE) {
            return String.format("SMARTBREW://receipt?tx=%s&item=%s&eur=%.2f",
                    txId, drinkName.replace(" ", "_"), totalPrice);
        }
        return "NONE";
    }

    /**
     * Purpose: Renders the digital receipt artifact (ASCII QR matrix or simulated email dispatch).
     *
     * @param record        Expected input: completed TransactionRecord.
     * @param networkOnline Expected input: current network state for email dispatch simulation.
     * @return Expected output: formatted receipt text ready for display.
     */
    private String buildReceiptOutput(TransactionRecord record, boolean networkOnline) {
        if (record.getReceiptMethod() == ReceiptMethod.QR_CODE) {
            return generateAsciiQrReceipt(record);
        }
        if (record.getReceiptMethod() == ReceiptMethod.EMAIL) {
            String status = networkOnline ? "SENT" : "QUEUED (will send when online)";
            String mailEntry = String.format("To: %s | Subject: SmartBrew Receipt %s | %s (EUR %.2f) | Status: %s",
                    record.getReceiptTarget(), record.getTransactionId(),
                    record.getBeverageName(), record.getTotalPrice(), status);
            simulatedEmailInbox.add(mailEntry);
            return "Email Receipt -> " + mailEntry;
        }
        return "No digital receipt requested.";
    }

    /**
     * Purpose: Generates a deterministic 9x9 ASCII QR code pattern encoding the transaction payload.
     *
     * @param record Expected input: completed TransactionRecord.
     * @return Expected output: multi-line string containing the ASCII QR matrix and URI payload.
     */
    public String generateAsciiQrReceipt(TransactionRecord record) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== QR RECEIPT (").append(record.getTransactionId()).append(") ===\n");
        int seed = Math.abs(record.getTransactionId().hashCode());
        int size = 9;
        for (int r = 0; r < size; r++) {
            sb.append("  ");
            for (int c = 0; c < size; c++) {
                boolean border = (r == 0 || r == size - 1 || c == 0 || c == size - 1);
                boolean finder = (r < 3 && c < 3) || (r < 3 && c >= size - 3) || (r >= size - 3 && c < 3);
                boolean dataBit = ((seed >> ((r * size + c) % 24)) & 1) == 1;
                sb.append((border || finder || dataBit) ? "##" : "  ");
            }
            sb.append("\n");
        }
        sb.append("Payload: ").append(record.getReceiptTarget());
        return sb.toString();
    }

    /**
     * Purpose: Returns an unmodifiable list of all recorded machine transactions.
     *
     * @return Expected output: chronological list of TransactionRecord entries.
     */
    public List<TransactionRecord> getAllTransactions() {
        return Collections.unmodifiableList(allTransactions);
    }

    /**
     * Purpose: Returns an unmodifiable list of simulated dispatched email receipts.
     *
     * @return Expected output: list of formatted email receipt strings.
     */
    public List<String> getSimulatedEmailInbox() {
        return Collections.unmodifiableList(simulatedEmailInbox);
    }

    /**
     * Represents the outcome of a payment and brewing checkout operation.
     *
     * @param approved      Expected field: true if payment succeeded and drink brewed.
     * @param transaction   Expected field: recorded TransactionRecord, or null if declined.
     * @param receiptOutput Expected field: formatted QR/Email receipt text.
     * @param message       Expected field: user-facing status or decline reason.
     */
    public record CheckoutOutcome(boolean approved, TransactionRecord transaction,
                                  String receiptOutput, String message) {
    }
}
