package edu.mdu.smartbrew.ui;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.DiagnosticEvent;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.NutritionSummary;
import edu.mdu.smartbrew.model.PaymentMethod;
import edu.mdu.smartbrew.model.ReceiptMethod;
import edu.mdu.smartbrew.model.RecommendationResult;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.TimeOfDay;
import edu.mdu.smartbrew.model.WeatherCondition;
import edu.mdu.smartbrew.service.AuthenticationService;
import edu.mdu.smartbrew.service.LocalLlmBaristaService;
import edu.mdu.smartbrew.service.MoodAnalyzerService;
import edu.mdu.smartbrew.service.PaymentAndReceiptService;
import edu.mdu.smartbrew.service.SmartBrewController;

import java.util.List;
import java.util.Set;

/**
 * Automated end-to-end showcase demonstrating all 10 implemented SmartBrew AI functionalities
 * in sequence for rapid verification and evaluation.
 */
public class DemoRunner {

    /**
     * Purpose: Executes a scripted walkthrough covering Functionalities 1 through 10 and prints output.
     *
     * @param controller Expected input: initialized SmartBrewController instance.
     */
    public void runAllDemonstrations(SmartBrewController controller) {
        System.out.println("==================================================================");
        System.out.println("       SMARTBREW AI - AUTOMATED 10-FUNCTIONALITY SHOWCASE         ");
        System.out.println("==================================================================");

        // F1: Account registration, NFC login & 3-attempt lockout
        System.out.println("\n[F1] Account Registration, NFC Tap Login & 3-Attempt Lockout");
        controller.registerAndSignIn("elena", "secret99", "NFC-3003", "elena@mdu.se", 20.00);
        System.out.println("  Registered & signed in: " + controller.getActiveUser().getUsername());
        controller.logoutUser();
        AuthenticationService.LoginResult nfcLogin = controller.loginWithNfc("NFC-1001");
        System.out.println("  NFC tap result: " + nfcLogin.message());
        for (int i = 1; i <= 3; i++) {
            AuthenticationService.LoginResult fail = controller.loginWithCredentials("maya", "wrong" + i);
            System.out.println("  Failed login #" + i + " for maya: " + fail.message());
        }

        // F2: Allergen profile management & flagging
        System.out.println("\n[F2] Allergen Profile Management & Automatic Drink Flagging");
        System.out.println("  Active user 'alex' allergens: " + controller.getActiveUser().getAllergens());
        Beverage latte = controller.getMenuService().findBeverageById("B2");
        Set<Allergen> warnings = controller.getAllergenWarnings(latte, latte.createDefaultCustomization());
        System.out.println("  Default Caffe Latte allergen warning for alex: " + warnings);

        // F3: Menu browsing, nutritional info & threshold depletion blocking
        System.out.println("\n[F3] Menu Browsing, Nutrition Info & Depleted Ingredient Blocking");
        controller.getMaintenanceService().setIngredientAmount("WHOLE_MILK", 50);
        for (Beverage b : controller.browseCategory(BeverageCategory.MILK_BASED)) {
            BeverageCustomization def = b.createDefaultCustomization();
            NutritionSummary ns = controller.calculateSummary(b, def);
            boolean avail = controller.isBeverageAvailable(b, def);
            System.out.printf("  %s | EUR %.2f | %d kcal | %d mg caffeine | %s%n",
                    b.getName(), ns.getTotalPrice(), ns.getCalories(), ns.getCaffeineMg(),
                    avail ? "AVAILABLE" : "DISABLED (Low: " + controller.getMissingIngredients(b, def) + ")");
        }

        // F4: Real-time customization & live recalculation
        System.out.println("\n[F4] Real-Time Beverage Customization (Switching to Oat Milk)");
        BeverageCustomization custom = new BeverageCustomization(
                MilkType.OAT_MILK, CoffeeStrength.EXTRA_SHOT, Temperature.EXTRA_HOT, SyrupType.VANILLA, 2);
        NutritionSummary customSummary = controller.calculateSummary(latte, custom);
        Set<Allergen> updatedWarnings = controller.getAllergenWarnings(latte, custom);
        System.out.printf("  Customized Latte: %s%n", custom);
        System.out.printf("  Updated Price: EUR %.2f | Calories: %d | Caffeine: %d mg | Sugar: %d g | Allergen conflict: %s%n",
                customSummary.getTotalPrice(), customSummary.getCalories(),
                customSummary.getCaffeineMg(), customSummary.getSugarGrams(), updatedWarnings);

        // F5: Saved custom recipes & one-touch ordering
        System.out.println("\n[F5] Saved Custom Recipes & One-Touch Ordering");
        SavedRecipe saved = controller.saveRecipe("Workday Power Oat", latte, custom);
        controller.modifySavedRecipe(saved, "Workday Power Oat v2", null);
        System.out.println("  Saved recipes for alex (" + controller.getActiveUser().getSavedRecipes().size()
                + "): latest = '" + saved.getRecipeName() + "'");

        // F6: Context-aware recommendation & dynamic menu reordering
        System.out.println("\n[F6] Context-Aware Recommendation & Dynamic Menu Reordering");
        controller.setCurrentTime(TimeOfDay.MORNING);
        controller.setCurrentWeather(WeatherCondition.COLD_RAINY);
        List<RecommendationResult> ranked = controller.getRecommendedMenu();
        for (int i = 0; i < 3; i++) {
            RecommendationResult r = ranked.get(i);
            System.out.printf("  #%d %s [Score %d]%s - %s%n",
                    i + 1, r.getBeverage().getName(), r.getScore(),
                    r.isHighlighted() ? " [RECOMMENDED]" : "", r.getReason());
        }

        // F7: In-memory mood analysis & Local LLM Barista
        System.out.println("\n[F7] Privacy-Preserving In-Memory Mood Scan & Local LLM Barista");
        MoodAnalyzerService.MoodRecommendation moodRec = controller.scanMoodInMemory("TIRED");
        System.out.println("  Mood: " + moodRec.mood().getDisplayName()
                + " | Suggestion: " + moodRec.beverage().getName()
                + " | RAM frame wiped: " + moodRec.bufferCleared());
        LocalLlmBaristaService.LlmDrinkTranslation llmOut =
                controller.askLocalLlmBarista("Give me something sweet with a kick, but low on dairy");
        System.out.println("  NL Prompt Translation: " + llmOut.explanation());

        // F8 & F9: Checkout, Offline Fallback, Transaction History & QR/Email Receipts
        System.out.println("\n[F8 & F9] Checkout, Offline Fallback, Transaction Log & Receipts");
        PaymentAndReceiptService.CheckoutOutcome onlineTx = controller.checkout(
                latte, custom, PaymentMethod.PREPAID_EMPLOYEE_CARD, ReceiptMethod.QR_CODE, null);
        System.out.println("  Online Prepaid Checkout: " + onlineTx.message());
        System.out.println(onlineTx.receiptOutput());

        controller.setNetworkOnline(false);
        PaymentAndReceiptService.CheckoutOutcome walletRejected = controller.checkout(
                latte, custom, PaymentMethod.APPLE_PAY, ReceiptMethod.EMAIL, null);
        System.out.println("  Offline Apple Pay attempt: " + walletRejected.message());
        PaymentAndReceiptService.CheckoutOutcome offlineEmv = controller.checkout(
                latte, custom, PaymentMethod.EMV_CARD, ReceiptMethod.EMAIL, "alex@office.com");
        System.out.println("  Offline EMV Card fallback: " + offlineEmv.message());
        System.out.println("  " + offlineEmv.receiptOutput());
        int synced = controller.setNetworkOnline(true);
        System.out.println("  Network restored -> Synced offline payments: " + synced);

        // F10: Secure Admin Mode, Refill, Bin Overflow Halt & Diagnostic Dashboard
        System.out.println("\n[F10] Secure Admin Mode, Refills, Bin Overflow Halt & Diagnostic Logs");
        boolean denied = controller.enterAdminMode("PIN", "0000");
        boolean granted = controller.enterAdminMode("PIN", "4829");
        System.out.println("  Admin wrong PIN granted? " + denied + " | Valid PIN granted? " + granted);
        controller.getMaintenanceService().refillIngredient("WHOLE_MILK");
        controller.getMaintenanceService().simulateBinLevels(2000, 150);
        System.out.println("  Machine halted on overflow? " + controller.getMaintenanceService().isMachineHalted()
                + " (" + controller.getMaintenanceService().getHaltReason() + ")");
        controller.getMaintenanceService().emptyWasteAndGroundBins();
        controller.getMaintenanceService().triggerFault("ERR_GRINDER", "Grinder Jammed");
        System.out.println("  Diagnostic logs recorded (" + controller.getMaintenanceService().getDiagnosticLogs().size() + " entries):");
        List<DiagnosticEvent> logs = controller.getMaintenanceService().getDiagnosticLogs();
        for (int i = Math.max(0, logs.size() - 5); i < logs.size(); i++) {
            System.out.println("    " + logs.get(i).formatLogEntry());
        }
        controller.getMaintenanceService().clearAllFaults();
        controller.exitAdminMode();

        System.out.println("\n==================================================================");
        System.out.println("          SHOWCASE COMPLETE - ALL 10 FEATURES EXECUTED            ");
        System.out.println("==================================================================");
    }
}
