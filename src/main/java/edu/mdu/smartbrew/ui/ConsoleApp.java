package edu.mdu.smartbrew.ui;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.DiagnosticEvent;
import edu.mdu.smartbrew.model.Ingredient;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.NutritionSummary;
import edu.mdu.smartbrew.model.PaymentMethod;
import edu.mdu.smartbrew.model.ReceiptMethod;
import edu.mdu.smartbrew.model.RecommendationResult;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.TimeOfDay;
import edu.mdu.smartbrew.model.TransactionRecord;
import edu.mdu.smartbrew.model.UserProfile;
import edu.mdu.smartbrew.model.WeatherCondition;
import edu.mdu.smartbrew.service.AuthenticationService;
import edu.mdu.smartbrew.service.InventoryAndMaintenanceService;
import edu.mdu.smartbrew.service.LocalLlmBaristaService;
import edu.mdu.smartbrew.service.MoodAnalyzerService;
import edu.mdu.smartbrew.service.PaymentAndReceiptService;
import edu.mdu.smartbrew.service.SmartBrewController;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * Main entry point for the SmartBrew AI interactive touchscreen simulator CLI.
 * Supports interactive terminal navigation as well as automated showcase via '--demo'.
 */
public class ConsoleApp {
    private final SmartBrewController controller = new SmartBrewController();
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Purpose: Launches either the automated 10-feature showcase ('--demo') or the interactive CLI.
     *
     * @param args Expected input: optional CLI arguments (pass '--demo' for non-interactive walkthrough).
     */
    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            new DemoRunner().runAllDemonstrations(app.controller);
            return;
        }
        app.runInteractiveLoop();
    }

    /**
     * Purpose: Runs the main interactive touchscreen menu loop until the user exits.
     */
    public void runInteractiveLoop() {
        boolean running = true;
        while (running) {
            printMainHeader();
            System.out.println(" 1. Account: Register / Login (Credentials or NFC) / Logout");
            System.out.println(" 2. Profile: Allergen Safety Settings & Order History");
            System.out.println(" 3. Recommended Menu (Dynamic AI Scoring & Reordering)");
            System.out.println(" 4. Browse Menu by Category & Order / Customize");
            System.out.println(" 5. Saved Custom Recipes (One-Touch Order / Edit)");
            System.out.println(" 6. Camera Mood Detection (In-Memory Privacy Scan)");
            System.out.println(" 7. Local LLM Natural-Language Barista");
            System.out.println(" 8. Environment Context (Time, Weather, Network Online/Offline)");
            System.out.println(" 9. Technician Admin Mode (Refills, Waste Bins, Faults, Logs)");
            System.out.println("10. Run Automated 10-Feature Showcase");
            System.out.println(" 0. Exit");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleAccountMenu();
                case "2" -> handleProfileMenu();
                case "3" -> handleRecommendedMenu();
                case "4" -> handleCategoryMenu();
                case "5" -> handleSavedRecipesMenu();
                case "6" -> handleMoodScan();
                case "7" -> handleLlmBarista();
                case "8" -> handleEnvironmentMenu();
                case "9" -> handleAdminLoginAndDashboard();
                case "10" -> new DemoRunner().runAllDemonstrations(controller);
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        System.out.println("SmartBrew AI shutting down. Goodbye!");
    }

    /**
     * Purpose: Prints the live machine status header (user, network, context, and halt alerts).
     */
    private void printMainHeader() {
        UserProfile user = controller.getActiveUser();
        InventoryAndMaintenanceService maint = controller.getMaintenanceService();
        System.out.println("\n==================================================================");
        System.out.printf(" SMARTBREW AI | User: %s | Network: %s | LLM: %s%n",
                user != null ? user.getUsername() + " (Prepaid: EUR "
                        + String.format("%.2f", user.getPrepaidBalance()) + ")" : "Guest",
                controller.isNetworkOnline() ? "ONLINE" : "OFFLINE (Fallback)",
                controller.getLlmBaristaService().isEnabled() ? "ON" : "OFF");
        System.out.printf(" Context: %s | Weather: %s | Waste: %d/%d ml | Grounds: %d/%d g%n",
                controller.getCurrentTime().name(),
                controller.isNetworkOnline() ? controller.getCurrentWeather().name() : "UNAVAILABLE",
                maint.getLiquidWasteMl(), InventoryAndMaintenanceService.LIQUID_WASTE_CAPACITY_ML,
                maint.getCoffeeGroundsGrams(), InventoryAndMaintenanceService.COFFEE_GROUNDS_CAPACITY_G);
        if (maint.isMachineHalted()) {
            System.out.println(" [!!! MACHINE HALTED: " + maint.getHaltReason() + " !!!]");
        } else if (maint.isWasteWarningActive()) {
            System.out.println(" [! ALERT: Waste/Ground bin near capacity (>= 80%).]");
        }
        System.out.println("==================================================================");
    }

    /**
     * Purpose: Handles user registration, credential login, NFC tap login, and logout.
     */
    private void handleAccountMenu() {
        System.out.println("\n--- Account & Authentication ---");
        System.out.println("Demo accounts: alex / coffee123 (NFC-1001), maya / brew2026 (NFC-2002)");
        System.out.println("1. Login with Credentials  2. Login via NFC Tap  3. Register New Account  4. Logout");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim();
        switch (c) {
            case "1" -> {
                System.out.print("Username: ");
                String u = scanner.nextLine();
                System.out.print("Password: ");
                String p = scanner.nextLine();
                AuthenticationService.LoginResult res = controller.loginWithCredentials(u, p);
                System.out.println(res.message());
            }
            case "2" -> {
                System.out.print("Tap NFC Card ID (e.g., NFC-1001): ");
                String nfc = scanner.nextLine();
                System.out.println(controller.loginWithNfc(nfc).message());
            }
            case "3" -> {
                System.out.print("New Username: ");
                String u = scanner.nextLine();
                System.out.print("Password: ");
                String p = scanner.nextLine();
                System.out.print("NFC Card ID (optional): ");
                String nfc = scanner.nextLine();
                System.out.print("Email for receipts: ");
                String email = scanner.nextLine();
                UserProfile created = controller.registerAndSignIn(u, p, nfc, email, 15.00);
                System.out.println(created != null
                        ? "Account created and signed in as " + created.getUsername() + " (Prepaid EUR 15.00)."
                        : "Registration failed (duplicate username/NFC or empty fields).");
            }
            case "4" -> {
                controller.logoutUser();
                System.out.println("Logged out to Guest mode.");
            }
            default -> System.out.println("Cancelled.");
        }
    }

    /**
     * Purpose: Displays and updates the logged-in user's allergen preferences and order history.
     */
    private void handleProfileMenu() {
        UserProfile user = controller.getActiveUser();
        if (user == null) {
            System.out.println("Please log in first to manage allergen preferences and order history.");
            return;
        }
        System.out.println("\n--- Profile: " + user.getUsername() + " ---");
        System.out.println("Active Allergens: " + user.getAllergens());
        System.out.println("Toggle Allergen: 1. DAIRY  2. NUTS  3. SOY  4. GLUTEN  0. View History & Back");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim();
        Allergen chosen = switch (c) {
            case "1" -> Allergen.DAIRY;
            case "2" -> Allergen.NUTS;
            case "3" -> Allergen.SOY;
            case "4" -> Allergen.GLUTEN;
            default -> null;
        };
        if (chosen != null) {
            boolean enabled = controller.toggleUserAllergen(chosen);
            System.out.println(chosen.getDisplayName() + (enabled ? " ADDED to" : " REMOVED from") + " profile.");
        }
        System.out.println("Order History (" + user.getOrderHistory().size() + "):");
        for (TransactionRecord tx : user.getOrderHistory()) {
            System.out.println("  " + tx.formatSummary());
        }
    }

    /**
     * Purpose: Renders dynamically scored and reordered beverage recommendations and lets the user order.
     */
    private void handleRecommendedMenu() {
        System.out.println("\n--- AI Recommended Menu (Sorted by Context Score) ---");
        List<RecommendationResult> ranked = controller.getRecommendedMenu();
        for (int i = 0; i < ranked.size(); i++) {
            RecommendationResult r = ranked.get(i);
            Beverage b = r.getBeverage();
            BeverageCustomization def = b.createDefaultCustomization();
            boolean available = controller.isBeverageAvailable(b, def);
            Set<Allergen> warn = controller.getAllergenWarnings(b, def);
            System.out.printf("%d. %s [Score:%d]%s | EUR %.2f | %s%s%n   Reason: %s%n",
                    i + 1, b.getName(), r.getScore(),
                    r.isHighlighted() ? " [RECOMMENDED]" : "",
                    b.getBasePrice(),
                    available ? "AVAILABLE" : "DISABLED (Low: " + controller.getMissingIngredients(b, def) + ")",
                    warn.isEmpty() ? "" : " | [! ALLERGEN: " + warn + "]",
                    r.getReason());
        }
        System.out.print("Select item number to customize/order (0 to cancel): ");
        int idx = readIntSafe(-1);
        if (idx >= 1 && idx <= ranked.size()) {
            Beverage chosen = ranked.get(idx - 1).getBeverage();
            customizeAndOrderFlow(chosen, chosen.createDefaultCustomization());
        }
    }

    /**
     * Purpose: Allows category browsing, nutritional inspection, depletion checks, and ordering.
     */
    private void handleCategoryMenu() {
        System.out.println("\n--- Browse Beverage Categories ---");
        BeverageCategory[] cats = BeverageCategory.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("%d. %s%n", i + 1, cats[i].getDisplayName());
        }
        System.out.print("Choose category: ");
        int catIdx = readIntSafe(-1);
        if (catIdx < 1 || catIdx > cats.length) {
            return;
        }
        List<Beverage> list = controller.browseCategory(cats[catIdx - 1]);
        for (int i = 0; i < list.size(); i++) {
            Beverage b = list.get(i);
            BeverageCustomization def = b.createDefaultCustomization();
            NutritionSummary ns = controller.calculateSummary(b, def);
            boolean available = controller.isBeverageAvailable(b, def);
            Set<Allergen> warn = controller.getAllergenWarnings(b, def);
            System.out.printf("%d. %s - %s%n   Price: EUR %.2f | %d kcal | %d mg caffeine | %d g sugar | %s%s%n",
                    i + 1, b.getName(), b.getDescription(),
                    ns.getTotalPrice(), ns.getCalories(), ns.getCaffeineMg(), ns.getSugarGrams(),
                    available ? "AVAILABLE" : "DISABLED (Low: " + controller.getMissingIngredients(b, def) + ")",
                    warn.isEmpty() ? "" : " | [! ALLERGEN: " + warn + "]");
        }
        System.out.print("Select drink number (0 to cancel): ");
        int idx = readIntSafe(-1);
        if (idx >= 1 && idx <= list.size()) {
            Beverage chosen = list.get(idx - 1);
            customizeAndOrderFlow(chosen, chosen.createDefaultCustomization());
        }
    }

    /**
     * Purpose: Manages saved custom recipes including one-touch ordering, renaming, and deletion.
     */
    private void handleSavedRecipesMenu() {
        UserProfile user = controller.getActiveUser();
        if (user == null) {
            System.out.println("Please log in to access saved custom recipes.");
            return;
        }
        List<SavedRecipe> recipes = user.getSavedRecipes();
        System.out.println("\n--- Saved Custom Recipes ---");
        if (recipes.isEmpty()) {
            System.out.println("No saved recipes yet. Customize any drink and choose 'Save Recipe'.");
            return;
        }
        for (int i = 0; i < recipes.size(); i++) {
            SavedRecipe r = recipes.get(i);
            Beverage b = controller.resolveRecipeBeverage(r);
            System.out.printf("%d. %s (%s: %s)%n",
                    i + 1, r.getRecipeName(), b != null ? b.getName() : "Unknown", r.getCustomization());
        }
        System.out.print("Select recipe number (0 to cancel): ");
        int idx = readIntSafe(-1);
        if (idx < 1 || idx > recipes.size()) {
            return;
        }
        SavedRecipe selected = recipes.get(idx - 1);
        Beverage base = controller.resolveRecipeBeverage(selected);
        if (base == null) {
            return;
        }
        System.out.println("1. One-Touch Order Now  2. Rename Recipe  3. Delete Recipe");
        String action = scanner.nextLine().trim();
        switch (action) {
            case "1" -> proceedToCheckout(base, selected.getCustomization());
            case "2" -> {
                System.out.print("New recipe name: ");
                controller.modifySavedRecipe(selected, scanner.nextLine(), null);
                System.out.println("Recipe renamed.");
            }
            case "3" -> {
                user.removeSavedRecipe(selected.getRecipeId());
                System.out.println("Recipe deleted.");
            }
            default -> System.out.println("Cancelled.");
        }
    }

    /**
     * Purpose: Runs the privacy-preserving in-memory camera mood scan and offers one-click ordering.
     */
    private void handleMoodScan() {
        System.out.println("\n--- Embedded Camera Mood Analysis (In-Memory Only) ---");
        System.out.println("Choose simulated mood cue: 1. TIRED  2. STRESSED  3. HAPPY  4. RELAXED");
        System.out.print("Choice: ");
        String cue = switch (scanner.nextLine().trim()) {
            case "2" -> "STRESSED";
            case "3" -> "HAPPY";
            case "4" -> "RELAXED";
            default -> "TIRED";
        };
        MoodAnalyzerService.MoodRecommendation rec = controller.scanMoodInMemory(cue);
        System.out.println("Detected Mood: " + rec.mood().getDisplayName());
        System.out.println("Privacy Check: Transient image buffer wiped in RAM = " + rec.bufferCleared());
        System.out.println("Suggested Recipe: " + rec.beverage().getName() + " (" + rec.customization() + ")");
        System.out.println("Rationale: " + rec.rationale());
        System.out.print("Customize or order this suggestion? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            customizeAndOrderFlow(rec.beverage(), rec.customization());
        }
    }

    /**
     * Purpose: Invokes the modular Local LLM Barista to convert natural language into a machine recipe.
     */
    private void handleLlmBarista() {
        if (!controller.getLlmBaristaService().isEnabled()) {
            System.out.println("Local LLM Barista module is currently DISABLED (enable in Admin Mode).");
            return;
        }
        System.out.println("\n--- Local LLM Natural Language Barista ---");
        System.out.println("Example: \"Give me something sweet with a kick, but low on dairy\"");
        System.out.print("Your request: ");
        String prompt = scanner.nextLine();
        LocalLlmBaristaService.LlmDrinkTranslation out = controller.askLocalLlmBarista(prompt);
        if (out == null) {
            System.out.println("Empty request cancelled.");
            return;
        }
        System.out.println(out.explanation());
        System.out.print("Proceed with this translated recipe? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            customizeAndOrderFlow(out.beverage(), out.customization());
        }
    }

    /**
     * Purpose: Guides real-time beverage customization, recipe saving, and order confirmation.
     *
     * @param beverage Expected input: base Beverage to customize.
     * @param config   Expected input: initial BeverageCustomization parameters.
     */
    private void customizeAndOrderFlow(Beverage beverage, BeverageCustomization config) {
        BeverageCustomization current = config.copy();
        boolean editing = true;
        while (editing) {
            NutritionSummary ns = controller.calculateSummary(beverage, current);
            Set<Allergen> warn = controller.getAllergenWarnings(beverage, current);
            boolean avail = controller.isBeverageAvailable(beverage, current);
            System.out.println("\n--- Customize: " + beverage.getName() + " ---");
            System.out.println("Current: " + current);
            System.out.printf("Summary: EUR %.2f | %d kcal | %d mg caffeine | %d g sugar | %s%n",
                    ns.getTotalPrice(), ns.getCalories(), ns.getCaffeineMg(), ns.getSugarGrams(),
                    avail ? "AVAILABLE" : "UNAVAILABLE (Missing: "
                            + controller.getMissingIngredients(beverage, current) + ")");
            if (!warn.isEmpty()) {
                System.out.println("[! ALLERGEN WARNING for your profile: " + warn + "]");
            }
            System.out.println("1. Change Milk  2. Change Strength  3. Change Temperature  4. Change Syrup");
            System.out.println("5. Save Custom Recipe  6. Confirm & Pay  0. Back");
            System.out.print("Choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    if (!beverage.isSupportsMilk()) {
                        System.out.println("This beverage does not support milk.");
                    } else {
                        current.setMilkType(chooseEnum("Select Milk:", MilkType.values(), current.getMilkType()));
                    }
                }
                case "2" -> current.setCoffeeStrength(
                        chooseEnum("Select Strength:", CoffeeStrength.values(), current.getCoffeeStrength()));
                case "3" -> current.setTemperature(
                        chooseEnum("Select Temperature:", Temperature.values(), current.getTemperature()));
                case "4" -> {
                    SyrupType syrup = chooseEnum("Select Syrup:", SyrupType.values(), current.getSyrupType());
                    int shots = 0;
                    if (syrup != SyrupType.NONE) {
                        System.out.print("Number of shots (1-3): ");
                        shots = Math.max(1, Math.min(3, readIntSafe(1)));
                    }
                    current.setSyrup(syrup, shots);
                }
                case "5" -> {
                    if (controller.getActiveUser() == null) {
                        System.out.println("Please log in first to save recipes.");
                    } else {
                        System.out.print("Enter recipe name: ");
                        SavedRecipe saved = controller.saveRecipe(scanner.nextLine(), beverage, current);
                        System.out.println(saved != null ? "Saved recipe '" + saved.getRecipeName() + "'!" : "Invalid name.");
                    }
                }
                case "6" -> {
                    proceedToCheckout(beverage, current);
                    editing = false;
                }
                case "0" -> editing = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    /**
     * Purpose: Executes order summary confirmation, payment method choice, and digital receipt output.
     *
     * @param beverage Expected input: ordered Beverage.
     * @param config   Expected input: finalized BeverageCustomization.
     */
    private void proceedToCheckout(Beverage beverage, BeverageCustomization config) {
        if (!controller.isBeverageAvailable(beverage, config)) {
            System.out.println("Cannot brew: " + (controller.getMaintenanceService().isMachineHalted()
                    ? controller.getMaintenanceService().getHaltReason()
                    : "Depleted ingredients -> " + controller.getMissingIngredients(beverage, config)));
            return;
        }
        NutritionSummary ns = controller.calculateSummary(beverage, config);
        System.out.printf("\nOrder Summary: %s (%s) -> Total: EUR %.2f%n",
                beverage.getName(), config, ns.getTotalPrice());
        PaymentMethod payMethod = chooseEnum("Select Payment Method:", PaymentMethod.values(), PaymentMethod.EMV_CARD);
        ReceiptMethod receiptMethod = chooseEnum("Select Receipt Option:", ReceiptMethod.values(), ReceiptMethod.QR_CODE);
        String emailOverride = null;
        if (receiptMethod == ReceiptMethod.EMAIL) {
            System.out.print("Email address (press Enter to use profile email): ");
            emailOverride = scanner.nextLine();
        }
        PaymentAndReceiptService.CheckoutOutcome outcome =
                controller.checkout(beverage, config, payMethod, receiptMethod, emailOverride);
        System.out.println(outcome.message());
        if (outcome.approved()) {
            System.out.println(outcome.receiptOutput());
        }
    }

    /**
     * Purpose: Allows toggling simulated time of day, weather API condition, and network connectivity.
     */
    private void handleEnvironmentMenu() {
        System.out.println("\n--- Environment & Network Simulation ---");
        System.out.println("1. Change Time of Day  2. Change Weather  3. Toggle Network Online/Offline");
        System.out.print("Choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> controller.setCurrentTime(
                    chooseEnum("Select Time of Day:", TimeOfDay.values(), controller.getCurrentTime()));
            case "2" -> controller.setCurrentWeather(
                    chooseEnum("Select Weather:", WeatherCondition.values(), controller.getCurrentWeather()));
            case "3" -> {
                int synced = controller.setNetworkOnline(!controller.isNetworkOnline());
                System.out.println("Network is now " + (controller.isNetworkOnline() ? "ONLINE" : "OFFLINE")
                        + (synced > 0 ? " (synced " + synced + " offline payment(s))." : "."));
            }
            default -> System.out.println("Cancelled.");
        }
    }

    /**
     * Purpose: Authenticates technician access and displays the Admin maintenance & diagnostics dashboard.
     */
    private void handleAdminLoginAndDashboard() {
        if (!controller.isAdminModeActive()) {
            System.out.println("\n--- Secure Technician Admin Authentication ---");
            System.out.println("1. Technician PIN (demo: 4829)  2. NFC Master Card (demo: NFC-MASTER-99)  3. Physical Key (demo: KEY-TECH-01)");
            System.out.print("Method: ");
            String method = switch (scanner.nextLine().trim()) {
                case "2" -> "NFC";
                case "3" -> "KEY";
                default -> "PIN";
            };
            System.out.print("Enter credential token: ");
            if (!controller.enterAdminMode(method, scanner.nextLine())) {
                System.out.println("ACCESS DENIED. Failed attempt logged.");
                return;
            }
        }

        boolean inAdmin = true;
        InventoryAndMaintenanceService maint = controller.getMaintenanceService();
        while (inAdmin) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.printf("Machine Halted: %s | Waste: %d/%d ml | Grounds: %d/%d g%n",
                    maint.isMachineHalted() ? "YES (" + maint.getHaltReason() + ")" : "NO",
                    maint.getLiquidWasteMl(), InventoryAndMaintenanceService.LIQUID_WASTE_CAPACITY_ML,
                    maint.getCoffeeGroundsGrams(), InventoryAndMaintenanceService.COFFEE_GROUNDS_CAPACITY_G);
            System.out.println("1. View Inventory  2. Refill One Ingredient  3. Refill All Ingredients");
            System.out.println("4. Empty Waste & Ground Bins  5. Simulate Bin Overflow  6. Trigger/Clear Fault");
            System.out.println("7. View Diagnostic Event Logs  8. Toggle Local LLM Agent  9. Unlock User Account  0. Exit Admin");
            System.out.print("Admin Choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    for (Ingredient ing : maint.getAllIngredients()) {
                        System.out.printf("  %-14s | %-22s | %4d / %4d %s%s%n",
                                ing.getId(), ing.getName(), ing.getCurrentAmount(), ing.getMaxCapacity(),
                                ing.getUnit(), ing.isBelowThreshold() ? " [LOW]" : "");
                    }
                }
                case "2" -> {
                    System.out.print("Enter Ingredient ID (e.g., WHOLE_MILK): ");
                    boolean ok = maint.refillIngredient(scanner.nextLine().trim().toUpperCase());
                    System.out.println(ok ? "Ingredient reset to max capacity." : "Unknown ingredient ID.");
                }
                case "3" -> {
                    maint.refillAllIngredients();
                    System.out.println("All ingredients reset to 100% capacity.");
                }
                case "4" -> {
                    maint.emptyWasteAndGroundBins();
                    System.out.println("Waste and coffee-ground bins emptied.");
                }
                case "5" -> {
                    maint.simulateBinLevels(2000, 500);
                    System.out.println("Simulated overflow -> Machine halted: " + maint.getHaltReason());
                }
                case "6" -> {
                    System.out.println("1. Trigger 'Grinder Jammed'  2. Trigger 'Water Heater Fault'  3. Clear Faults");
                    String fc = scanner.nextLine().trim();
                    if ("1".equals(fc)) {
                        maint.triggerFault("ERR_GRINDER", "Grinder Jammed");
                    } else if ("2".equals(fc)) {
                        maint.triggerFault("ERR_HEATER", "Water Heater Fault");
                    } else {
                        maint.clearAllFaults();
                    }
                }
                case "7" -> {
                    for (DiagnosticEvent ev : maint.getDiagnosticLogs()) {
                        System.out.println("  " + ev.formatLogEntry());
                    }
                }
                case "8" -> {
                    boolean next = !controller.getLlmBaristaService().isEnabled();
                    controller.getLlmBaristaService().setEnabled(next);
                    System.out.println("Local LLM Barista is now " + (next ? "ENABLED" : "DISABLED"));
                }
                case "9" -> {
                    System.out.print("Username to unlock: ");
                    boolean unlocked = controller.getAuthService().unlockUserAccount(scanner.nextLine());
                    System.out.println(unlocked ? "User unlocked." : "User not found.");
                }
                case "0" -> {
                    controller.exitAdminMode();
                    inAdmin = false;
                }
                default -> System.out.println("Invalid admin option.");
            }
        }
    }

    /**
     * Purpose: Helper method to prompt the user to pick one value from an enum list.
     *
     * @param prompt       Expected input: prompt title displayed above the options.
     * @param values       Expected input: array of enum constants.
     * @param defaultValue Expected input: fallback enum value on invalid selection.
     * @param <T>          Expected type: Enum type.
     * @return Expected output: selected enum value (or defaultValue if out of range).
     */
    private <T extends Enum<T>> T chooseEnum(String prompt, T[] values, T defaultValue) {
        System.out.println(prompt);
        for (int i = 0; i < values.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, values[i]);
        }
        System.out.print("Choice: ");
        int idx = readIntSafe(-1);
        if (idx >= 1 && idx <= values.length) {
            return values[idx - 1];
        }
        return defaultValue;
    }

    /**
     * Purpose: Safely reads an integer from stdin without throwing NumberFormatException.
     *
     * @param fallback Expected input: default integer returned when parsing fails.
     * @return Expected output: parsed integer or fallback value.
     */
    private int readIntSafe(int fallback) {
        String raw = scanner.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
