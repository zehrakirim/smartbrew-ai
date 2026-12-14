package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.NutritionSummary;
import edu.mdu.smartbrew.model.PaymentMethod;
import edu.mdu.smartbrew.model.ReceiptMethod;
import edu.mdu.smartbrew.model.RecommendationResult;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.TimeOfDay;
import edu.mdu.smartbrew.model.UserProfile;
import edu.mdu.smartbrew.model.WeatherCondition;

import java.util.List;
import java.util.Set;

/**
 * Facade controller coordinating all 10 SmartBrew AI core functionalities,
 * active user session, simulated environment context (time, weather, network),
 * and technician admin mode state.
 */
public class SmartBrewController {
    private final InventoryAndMaintenanceService maintenanceService;
    private final AuthenticationService authService;
    private final MenuAndCustomizationService menuService;
    private final RecommendationService recommendationService;
    private final MoodAnalyzerService moodAnalyzerService;
    private final LocalLlmBaristaService llmBaristaService;
    private final PaymentAndReceiptService paymentService;

    private UserProfile activeUser = null;
    private boolean adminModeActive = false;
    private boolean networkOnline = true;
    private TimeOfDay currentTime = TimeOfDay.MORNING;
    private WeatherCondition currentWeather = WeatherCondition.COLD_RAINY;

    /**
     * Purpose: Constructs and wires all SmartBrew AI services into a ready-to-run controller.
     */
    public SmartBrewController() {
        this.maintenanceService = new InventoryAndMaintenanceService();
        this.authService = new AuthenticationService(maintenanceService);
        this.menuService = new MenuAndCustomizationService();
        this.recommendationService = new RecommendationService();
        this.moodAnalyzerService = new MoodAnalyzerService();
        this.llmBaristaService = new LocalLlmBaristaService();
        this.paymentService = new PaymentAndReceiptService(maintenanceService);
    }

    /**
     * Purpose: Registers a new customer account and sets it as the active session if successful.
     *
     * @param username       Expected input: unique username.
     * @param password       Expected input: password.
     * @param nfcCardId      Expected input: optional NFC tag ID.
     * @param email          Expected input: email address for receipts.
     * @param initialBalance Expected input: prepaid employee balance in EUR.
     * @return Expected output: created UserProfile, or null if registration failed.
     */
    public UserProfile registerAndSignIn(String username, String password, String nfcCardId,
                                         String email, double initialBalance) {
        UserProfile created = authService.registerUser(username, password, nfcCardId, email, initialBalance);
        if (created != null) {
            this.activeUser = created;
        }
        return created;
    }

    /**
     * Purpose: Authenticates a user with username and password.
     *
     * @param username Expected input: account username.
     * @param password Expected input: account password.
     * @return Expected output: LoginResult with session status and message.
     */
    public AuthenticationService.LoginResult loginWithCredentials(String username, String password) {
        AuthenticationService.LoginResult result = authService.loginWithCredentials(username, password);
        if (result.success()) {
            this.activeUser = result.user();
        }
        return result;
    }

    /**
     * Purpose: Authenticates a user via NFC/employee card tap.
     *
     * @param nfcCardId Expected input: scanned NFC card ID.
     * @return Expected output: LoginResult with session status and message.
     */
    public AuthenticationService.LoginResult loginWithNfc(String nfcCardId) {
        AuthenticationService.LoginResult result = authService.loginWithNfc(nfcCardId);
        if (result.success()) {
            this.activeUser = result.user();
        }
        return result;
    }

    /**
     * Purpose: Logs out the current user and returns to Guest mode.
     */
    public void logoutUser() {
        this.activeUser = null;
    }

    /**
     * Purpose: Returns the currently logged-in UserProfile, or null in Guest mode.
     *
     * @return Expected output: active UserProfile or null.
     */
    public UserProfile getActiveUser() {
        return activeUser;
    }

    /**
     * Purpose: Toggles an allergen in the currently logged-in user's profile.
     *
     * @param allergen Expected input: Allergen enum to toggle.
     * @return Expected output: true if allergen is now active; false if removed or no user logged in.
     */
    public boolean toggleUserAllergen(Allergen allergen) {
        if (activeUser == null) {
            return false;
        }
        return activeUser.toggleAllergen(allergen);
    }

    /**
     * Purpose: Returns the dynamically scored and reordered beverage menu for the touchscreen UI.
     *
     * @return Expected output: sorted list of RecommendationResult items.
     */
    public List<RecommendationResult> getRecommendedMenu() {
        return recommendationService.rankCatalog(
                menuService.getAllBeverages(), activeUser, currentTime, currentWeather, networkOnline);
    }

    /**
     * Purpose: Lists beverages in a specific category.
     *
     * @param category Expected input: BeverageCategory filter.
     * @return Expected output: list of Beverage items in that category.
     */
    public List<Beverage> browseCategory(BeverageCategory category) {
        return menuService.getBeveragesByCategory(category);
    }

    /**
     * Purpose: Checks whether a customized beverage is currently brewable.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: true if ingredients are sufficient and machine is not halted.
     */
    public boolean isBeverageAvailable(Beverage beverage, BeverageCustomization customization) {
        return maintenanceService.isAvailable(beverage, customization);
    }

    /**
     * Purpose: Returns the missing or low-threshold ingredient names preventing selection.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: list of depleted/low ingredient names.
     */
    public List<String> getMissingIngredients(Beverage beverage, BeverageCustomization customization) {
        return maintenanceService.getMissingIngredients(beverage, customization);
    }

    /**
     * Purpose: Computes live nutritional metrics and total price for a configured drink.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: NutritionSummary with price, calories, caffeine, and sugar.
     */
    public NutritionSummary calculateSummary(Beverage beverage, BeverageCustomization customization) {
        return menuService.calculateNutritionAndPrice(beverage, customization);
    }

    /**
     * Purpose: Returns allergens in the configured drink that match the active user's profile.
     *
     * @param beverage      Expected input: target Beverage.
     * @param customization Expected input: applied BeverageCustomization.
     * @return Expected output: set of conflicting Allergen tags.
     */
    public Set<Allergen> getAllergenWarnings(Beverage beverage, BeverageCustomization customization) {
        return menuService.getMatchingUserAllergens(activeUser, beverage, customization);
    }

    /**
     * Purpose: Saves a custom recipe to the active user's profile for one-touch ordering.
     *
     * @param recipeName    Expected input: custom recipe title.
     * @param beverage      Expected input: base Beverage.
     * @param customization Expected input: BeverageCustomization parameters.
     * @return Expected output: created SavedRecipe, or null if not logged in.
     */
    public SavedRecipe saveRecipe(String recipeName, Beverage beverage, BeverageCustomization customization) {
        return menuService.saveCustomRecipe(activeUser, recipeName, beverage, customization);
    }

    /**
     * Purpose: Updates an existing saved recipe's name or customization parameters.
     *
     * @param recipe           Expected input: SavedRecipe to modify.
     * @param newName          Expected input: replacement name (or null to keep).
     * @param newCustomization Expected input: replacement customization (or null to keep).
     */
    public void modifySavedRecipe(SavedRecipe recipe, String newName, BeverageCustomization newCustomization) {
        menuService.modifySavedRecipe(recipe, newName, newCustomization);
    }

    /**
     * Purpose: Resolves the base Beverage for a SavedRecipe to enable one-touch ordering.
     *
     * @param recipe Expected input: SavedRecipe from user profile.
     * @return Expected output: matching catalog Beverage, or null if unavailable.
     */
    public Beverage resolveRecipeBeverage(SavedRecipe recipe) {
        return recipe == null ? null : menuService.findBeverageById(recipe.getBaseBeverageId());
    }

    /**
     * Purpose: Runs privacy-preserving in-memory mood analysis and returns a tailored recipe.
     *
     * @param simulatedSignal Expected input: mood cue ("TIRED", "STRESSED", "HAPPY", "RELAXED").
     * @return Expected output: MoodRecommendation with zeroed transient image buffer confirmation.
     */
    public MoodAnalyzerService.MoodRecommendation scanMoodInMemory(String simulatedSignal) {
        return moodAnalyzerService.analyzeInMemory(simulatedSignal, menuService);
    }

    /**
     * Purpose: Translates a free-form natural language drink request via the modular Local LLM Barista.
     *
     * @param prompt Expected input: natural language drink request string.
     * @return Expected output: LlmDrinkTranslation, or null if module disabled or prompt blank.
     */
    public LocalLlmBaristaService.LlmDrinkTranslation askLocalLlmBarista(String prompt) {
        return llmBaristaService.translateRequest(prompt, menuService);
    }

    /**
     * Purpose: Confirms, pays for, brews, and logs an order while generating the chosen digital receipt.
     *
     * @param beverage      Expected input: chosen Beverage.
     * @param customization Expected input: chosen BeverageCustomization.
     * @param paymentMethod Expected input: chosen PaymentMethod.
     * @param receiptMethod Expected input: chosen ReceiptMethod.
     * @param customEmail   Expected input: email address override (optional).
     * @return Expected output: CheckoutOutcome with approval status, transaction, and receipt.
     */
    public PaymentAndReceiptService.CheckoutOutcome checkout(Beverage beverage,
                                                             BeverageCustomization customization,
                                                             PaymentMethod paymentMethod,
                                                             ReceiptMethod receiptMethod,
                                                             String customEmail) {
        NutritionSummary summary = calculateSummary(beverage, customization);
        return paymentService.processCheckout(
                activeUser, beverage, customization, summary.getTotalPrice(),
                paymentMethod, receiptMethod, customEmail, networkOnline);
    }

    /**
     * Purpose: Authenticates and activates technician Admin Mode.
     *
     * @param authMethod Expected input: "KEY", "NFC", or "PIN".
     * @param token      Expected input: technician secret/token.
     * @return Expected output: true if admin authentication succeeded.
     */
    public boolean enterAdminMode(String authMethod, String token) {
        boolean ok = authService.authenticateAdmin(authMethod, token);
        if (ok) {
            this.adminModeActive = true;
        }
        return ok;
    }

    /**
     * Purpose: Exits technician Admin Mode back to normal user mode.
     */
    public void exitAdminMode() {
        this.adminModeActive = false;
    }

    /**
     * Purpose: Indicates whether Admin Mode is currently active.
     *
     * @return Expected output: true if technician session is active.
     */
    public boolean isAdminModeActive() {
        return adminModeActive;
    }

    /**
     * Purpose: Returns whether external network services (weather API, digital wallets) are online.
     *
     * @return Expected output: true if online; false if in offline fallback mode.
     */
    public boolean isNetworkOnline() {
        return networkOnline;
    }

    /**
     * Purpose: Toggles network connectivity and automatically syncs queued offline payments when online.
     *
     * @param online Expected input: true for online mode; false to simulate network outage.
     * @return Expected output: count of offline transactions synced (0 if offline or none pending).
     */
    public int setNetworkOnline(boolean online) {
        this.networkOnline = online;
        maintenanceService.recordEvent("NET_STATE", online ? "INFO" : "WARN",
                online ? "Network connectivity restored." : "Network offline: fallback mode active.");
        if (online) {
            return paymentService.syncOfflineTransactions(true);
        }
        return 0;
    }

    /**
     * Purpose: Returns the simulated time of day for recommendation scoring.
     *
     * @return Expected output: current TimeOfDay enum.
     */
    public TimeOfDay getCurrentTime() {
        return currentTime;
    }

    /**
     * Purpose: Updates the simulated time of day for recommendation scoring.
     *
     * @param currentTime Expected input: TimeOfDay value.
     */
    public void setCurrentTime(TimeOfDay currentTime) {
        this.currentTime = currentTime;
    }

    /**
     * Purpose: Returns the simulated weather condition.
     *
     * @return Expected output: current WeatherCondition enum.
     */
    public WeatherCondition getCurrentWeather() {
        return currentWeather;
    }

    /**
     * Purpose: Updates the simulated weather condition.
     *
     * @param currentWeather Expected input: WeatherCondition value.
     */
    public void setCurrentWeather(WeatherCondition currentWeather) {
        this.currentWeather = currentWeather;
    }

    /**
     * Purpose: Exposes the underlying AuthenticationService.
     *
     * @return Expected output: AuthenticationService instance.
     */
    public AuthenticationService getAuthService() {
        return authService;
    }

    /**
     * Purpose: Exposes the underlying MenuAndCustomizationService.
     *
     * @return Expected output: MenuAndCustomizationService instance.
     */
    public MenuAndCustomizationService getMenuService() {
        return menuService;
    }

    /**
     * Purpose: Exposes the underlying InventoryAndMaintenanceService.
     *
     * @return Expected output: InventoryAndMaintenanceService instance.
     */
    public InventoryAndMaintenanceService getMaintenanceService() {
        return maintenanceService;
    }

    /**
     * Purpose: Exposes the underlying LocalLlmBaristaService.
     *
     * @return Expected output: LocalLlmBaristaService instance.
     */
    public LocalLlmBaristaService getLlmBaristaService() {
        return llmBaristaService;
    }

    /**
     * Purpose: Exposes the underlying PaymentAndReceiptService.
     *
     * @return Expected output: PaymentAndReceiptService instance.
     */
    public PaymentAndReceiptService getPaymentService() {
        return paymentService;
    }

    /**
     * Purpose: Exposes the underlying MoodAnalyzerService.
     *
     * @return Expected output: MoodAnalyzerService instance.
     */
    public MoodAnalyzerService getMoodAnalyzerService() {
        return moodAnalyzerService;
    }
}
