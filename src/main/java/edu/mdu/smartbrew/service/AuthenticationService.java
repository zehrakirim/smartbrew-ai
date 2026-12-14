package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.UserProfile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles user account registration, credential and NFC/card tap authentication,
 * 3-attempt lockout enforcement, and secure technician admin mode access.
 */
public class AuthenticationService {
    private static final String VALID_PHYSICAL_KEY = "KEY-TECH-01";
    private static final String VALID_NFC_MASTER = "NFC-MASTER-99";
    private static final String VALID_ADMIN_PIN = "4829";

    private final Map<String, UserProfile> usersByUsername = new LinkedHashMap<>();
    private final Map<String, UserProfile> usersByNfc = new LinkedHashMap<>();
    private final InventoryAndMaintenanceService maintenanceService;
    private int nextUserSeq = 3;

    /**
     * Purpose: Initializes AuthenticationService with seeded demo accounts and diagnostic logging.
     *
     * @param maintenanceService Expected input: InventoryAndMaintenanceService for audit/security logging.
     */
    public AuthenticationService(InventoryAndMaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
        seedDemoUsers();
    }

    /**
     * Purpose: Pre-populates sample user accounts for immediate demonstration and testing.
     */
    private void seedDemoUsers() {
        UserProfile alex = new UserProfile("U1", "alex", "coffee123", "NFC-1001", "alex@office.com", 25.00);
        alex.setPreferredMilk(MilkType.OAT_MILK);
        alex.addAllergen(Allergen.DAIRY);
        alex.addSavedRecipe(new SavedRecipe(
                "R1",
                "Morning Oat Kick",
                "B2",
                new BeverageCustomization(MilkType.OAT_MILK, CoffeeStrength.EXTRA_SHOT,
                        Temperature.EXTRA_HOT, SyrupType.VANILLA, 1)
        ));
        storeUser(alex);

        UserProfile maya = new UserProfile("U2", "maya", "brew2026", "NFC-2002", "maya@office.com", 18.50);
        maya.setPreferredMilk(MilkType.WHOLE_MILK);
        storeUser(maya);
    }

    /**
     * Purpose: Indexes a UserProfile into username and NFC lookup maps.
     *
     * @param user Expected input: UserProfile instance to register in lookup maps.
     */
    private void storeUser(UserProfile user) {
        usersByUsername.put(user.getUsername().toLowerCase(), user);
        if (user.getNfcCardId() != null && !user.getNfcCardId().isBlank()) {
            usersByNfc.put(user.getNfcCardId().toUpperCase(), user);
        }
    }

    /**
     * Purpose: Registers a new user profile with optional NFC card ID and initial prepaid balance.
     *
     * @param username       Expected input: unique username (non-blank).
     * @param password       Expected input: non-blank password.
     * @param nfcCardId      Expected input: optional NFC card identifier (may be blank or null).
     * @param email          Expected input: user email for receipt delivery.
     * @param initialBalance Expected input: initial prepaid employee balance in EUR.
     * @return Expected output: created UserProfile, or null if username/NFC already exists or input invalid.
     */
    public UserProfile registerUser(String username, String password, String nfcCardId,
                                    String email, double initialBalance) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        String key = username.trim().toLowerCase();
        if (usersByUsername.containsKey(key)) {
            return null;
        }
        String cleanNfc = (nfcCardId == null || nfcCardId.isBlank()) ? null : nfcCardId.trim().toUpperCase();
        if (cleanNfc != null && usersByNfc.containsKey(cleanNfc)) {
            return null;
        }
        String userId = "U" + (nextUserSeq++);
        UserProfile created = new UserProfile(userId, username.trim(), password, cleanNfc,
                email == null ? "" : email.trim(), initialBalance);
        storeUser(created);
        maintenanceService.recordEvent("USER_REG", "INFO",
                "Registered new user profile: " + created.getUsername());
        return created;
    }

    /**
     * Purpose: Authenticates a user using username and password, locking the account after 3 failures.
     *
     * @param username Expected input: account username.
     * @param password Expected input: candidate password.
     * @return Expected output: LoginResult containing success flag, user profile (if valid), and message.
     */
    public LoginResult loginWithCredentials(String username, String password) {
        if (username == null || password == null) {
            return new LoginResult(false, null, "Username and password are required.");
        }
        UserProfile user = usersByUsername.get(username.trim().toLowerCase());
        if (user == null) {
            return new LoginResult(false, null, "Unknown username.");
        }
        if (user.isLocked()) {
            return new LoginResult(false, null,
                    "Account '" + user.getUsername() + "' is LOCKED after 3 failed attempts. Contact technician.");
        }
        if (user.checkPassword(password)) {
            user.resetLoginFailures();
            return new LoginResult(true, user, "Welcome back, " + user.getUsername() + "!");
        }
        user.recordFailedLogin();
        if (user.isLocked()) {
            maintenanceService.recordEvent("AUTH_LOCK", "WARN",
                    "User account locked after 3 failed login attempts: " + user.getUsername());
            return new LoginResult(false, null,
                    "Incorrect password. Account is now LOCKED after 3 failed attempts.");
        }
        int remaining = 3 - user.getFailedLoginAttempts();
        return new LoginResult(false, null,
                "Incorrect password. " + remaining + " attempt(s) remaining before lock.");
    }

    /**
     * Purpose: Authenticates a user instantly via NFC or employee card tap.
     *
     * @param nfcCardId Expected input: scanned NFC/card identifier string.
     * @return Expected output: LoginResult indicating success, unknown tag, or locked status.
     */
    public LoginResult loginWithNfc(String nfcCardId) {
        if (nfcCardId == null || nfcCardId.isBlank()) {
            return new LoginResult(false, null, "No NFC card detected.");
        }
        UserProfile user = usersByNfc.get(nfcCardId.trim().toUpperCase());
        if (user == null) {
            return new LoginResult(false, null, "Unrecognized NFC card: " + nfcCardId);
        }
        if (user.isLocked()) {
            return new LoginResult(false, null,
                    "Account linked to NFC card is LOCKED. Technician unlock required.");
        }
        user.resetLoginFailures();
        return new LoginResult(true, user,
                "NFC tap accepted! Logged in as " + user.getUsername() + ".");
    }

    /**
     * Purpose: Verifies technician credentials (Physical Key, NFC Master Card, or PIN) for Admin Mode.
     *
     * @param authMethod Expected input: "KEY", "NFC", or "PIN".
     * @param token      Expected input: key code, NFC master ID, or technician PIN.
     * @return Expected output: true if admin authentication succeeds; false otherwise (event logged).
     */
    public boolean authenticateAdmin(String authMethod, String token) {
        if (authMethod == null || token == null) {
            return false;
        }
        String method = authMethod.trim().toUpperCase();
        String secret = token.trim();
        boolean valid = switch (method) {
            case "KEY" -> VALID_PHYSICAL_KEY.equalsIgnoreCase(secret);
            case "NFC" -> VALID_NFC_MASTER.equalsIgnoreCase(secret);
            case "PIN" -> VALID_ADMIN_PIN.equals(secret);
            default -> false;
        };
        if (valid) {
            maintenanceService.recordEvent("ADMIN_LOGIN", "INFO",
                    "Technician entered Admin Mode via " + method + ".");
        } else {
            maintenanceService.recordEvent("ADMIN_DENIED", "WARN",
                    "Failed Admin Mode authentication attempt via " + method + ".");
        }
        return valid;
    }

    /**
     * Purpose: Unlocks a locked user account from Admin Mode.
     *
     * @param username Expected input: username of the locked account.
     * @return Expected output: true if user existed and was unlocked; false otherwise.
     */
    public boolean unlockUserAccount(String username) {
        if (username == null) {
            return false;
        }
        UserProfile user = usersByUsername.get(username.trim().toLowerCase());
        if (user == null) {
            return false;
        }
        user.resetLoginFailures();
        maintenanceService.recordEvent("USER_UNLOCK", "INFO",
                "Technician unlocked account: " + user.getUsername());
        return true;
    }

    /**
     * Purpose: Looks up an existing user profile by username.
     *
     * @param username Expected input: account username.
     * @return Expected output: UserProfile if found, or null.
     */
    public UserProfile findUser(String username) {
        if (username == null) {
            return null;
        }
        return usersByUsername.get(username.trim().toLowerCase());
    }

    /**
     * Represents the outcome of a user login attempt.
     *
     * @param success Expected field: true if authentication succeeded.
     * @param user    Expected field: authenticated UserProfile, or null on failure.
     * @param message Expected field: human-readable status or error message.
     */
    public record LoginResult(boolean success, UserProfile user, String message) {
    }
}
