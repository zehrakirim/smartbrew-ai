package edu.mdu.smartbrew.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a registered SmartBrew AI user profile including authentication credentials,
 * NFC card ID, dietary allergens, saved custom recipes, prepaid employee balance, and order history.
 */
public class UserProfile {
    private final String userId;
    private final String username;
    private final String password;
    private final String nfcCardId;
    private final String email;
    private int failedLoginAttempts;
    private boolean locked;
    private double prepaidBalance;
    private MilkType preferredMilk;
    private final Set<Allergen> allergens;
    private final List<SavedRecipe> savedRecipes;
    private final List<TransactionRecord> orderHistory;

    /**
     * Purpose: Constructs a UserProfile with authentication credentials and initial preferences.
     *
     * @param userId         Expected input: unique user ID string.
     * @param username       Expected input: unique login username.
     * @param password       Expected input: user password.
     * @param nfcCardId      Expected input: optional NFC card identifier (may be null or empty).
     * @param email          Expected input: email address for digital receipts.
     * @param prepaidBalance Expected input: initial prepaid employee card balance in EUR.
     */
    public UserProfile(String userId, String username, String password, String nfcCardId,
                       String email, double prepaidBalance) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.nfcCardId = nfcCardId;
        this.email = email;
        this.prepaidBalance = Math.max(0.0, prepaidBalance);
        this.preferredMilk = MilkType.WHOLE_MILK;
        this.allergens = EnumSet.noneOf(Allergen.class);
        this.savedRecipes = new ArrayList<>();
        this.orderHistory = new ArrayList<>();
    }

    /**
     * Purpose: Returns the unique user identifier.
     *
     * @return Expected output: user ID string.
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Purpose: Returns the username used for credential login.
     *
     * @return Expected output: username string.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Purpose: Verifies whether a candidate password matches the stored user password.
     *
     * @param candidatePassword Expected input: plaintext password entered at login.
     * @return Expected output: true if passwords match exactly; false otherwise.
     */
    public boolean checkPassword(String candidatePassword) {
        return password.equals(candidatePassword);
    }

    /**
     * Purpose: Returns the linked NFC card ID for tap-based authentication.
     *
     * @return Expected output: NFC card ID string or null.
     */
    public String getNfcCardId() {
        return nfcCardId;
    }

    /**
     * Purpose: Returns the user's email address for digital receipt delivery.
     *
     * @return Expected output: email address string.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Purpose: Returns the count of consecutive failed password attempts.
     *
     * @return Expected output: non-negative integer count.
     */
    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    /**
     * Purpose: Increments the failed login counter and locks the account at 3 failures.
     */
    public void recordFailedLogin() {
        failedLoginAttempts++;
        if (failedLoginAttempts >= 3) {
            locked = true;
        }
    }

    /**
     * Purpose: Resets failed login attempt count and clears any lockout state.
     */
    public void resetLoginFailures() {
        failedLoginAttempts = 0;
        locked = false;
    }

    /**
     * Purpose: Indicates whether the account is currently locked due to failed attempts.
     *
     * @return Expected output: true if locked; false otherwise.
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Purpose: Returns the available prepaid employee card balance.
     *
     * @return Expected output: balance in EUR.
     */
    public double getPrepaidBalance() {
        return prepaidBalance;
    }

    /**
     * Purpose: Deducts an amount from the user's prepaid employee card if funds suffice.
     *
     * @param amount Expected input: positive charge amount in EUR.
     * @return Expected output: true if deduction succeeded; false if balance is insufficient.
     */
    public boolean deductPrepaid(double amount) {
        if (amount < 0 || prepaidBalance < amount) {
            return false;
        }
        prepaidBalance = Math.round((prepaidBalance - amount) * 100.0) / 100.0;
        return true;
    }

    /**
     * Purpose: Returns the user's preferred default milk type.
     *
     * @return Expected output: preferred MilkType enum.
     */
    public MilkType getPreferredMilk() {
        return preferredMilk;
    }

    /**
     * Purpose: Updates the user's preferred default milk type.
     *
     * @param preferredMilk Expected input: chosen MilkType enum.
     */
    public void setPreferredMilk(MilkType preferredMilk) {
        this.preferredMilk = preferredMilk;
    }

    /**
     * Purpose: Returns an unmodifiable view of allergens flagged in this user's profile.
     *
     * @return Expected output: set of Allergen values.
     */
    public Set<Allergen> getAllergens() {
        return Collections.unmodifiableSet(allergens);
    }

    /**
     * Purpose: Adds or removes an allergen from the user's dietary safety profile.
     *
     * @param allergen Expected input: Allergen enum to toggle.
     * @return Expected output: true if the allergen is now enabled; false if removed.
     */
    public boolean toggleAllergen(Allergen allergen) {
        if (allergens.contains(allergen)) {
            allergens.remove(allergen);
            return false;
        }
        allergens.add(allergen);
        return true;
    }

    /**
     * Purpose: Explicitly sets an allergen in the user's profile without toggling.
     *
     * @param allergen Expected input: Allergen enum to add.
     */
    public void addAllergen(Allergen allergen) {
        allergens.add(allergen);
    }

    /**
     * Purpose: Returns an unmodifiable list of custom beverage recipes saved by this user.
     *
     * @return Expected output: list of SavedRecipe objects.
     */
    public List<SavedRecipe> getSavedRecipes() {
        return Collections.unmodifiableList(savedRecipes);
    }

    /**
     * Purpose: Adds a custom beverage recipe to the user's profile.
     *
     * @param recipe Expected input: SavedRecipe object to store.
     */
    public void addSavedRecipe(SavedRecipe recipe) {
        savedRecipes.add(recipe);
    }

    /**
     * Purpose: Removes a saved recipe by its identifier.
     *
     * @param recipeId Expected input: ID of the recipe to remove.
     * @return Expected output: true if a matching recipe was removed; false otherwise.
     */
    public boolean removeSavedRecipe(String recipeId) {
        return savedRecipes.removeIf(r -> r.getRecipeId().equals(recipeId));
    }

    /**
     * Purpose: Returns an unmodifiable list of completed transactions made by this user.
     *
     * @return Expected output: list of TransactionRecord entries.
     */
    public List<TransactionRecord> getOrderHistory() {
        return Collections.unmodifiableList(orderHistory);
    }

    /**
     * Purpose: Appends a completed transaction record to the user's order history.
     *
     * @param record Expected input: TransactionRecord created upon checkout.
     */
    public void addTransaction(TransactionRecord record) {
        orderHistory.add(record);
    }
}
