package edu.mdu.smartbrew;

import edu.mdu.smartbrew.model.Allergen;
import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.MoodState;
import edu.mdu.smartbrew.model.NutritionSummary;
import edu.mdu.smartbrew.model.PaymentMethod;
import edu.mdu.smartbrew.model.ReceiptMethod;
import edu.mdu.smartbrew.model.RecommendationResult;
import edu.mdu.smartbrew.model.SavedRecipe;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.TimeOfDay;
import edu.mdu.smartbrew.model.UserProfile;
import edu.mdu.smartbrew.model.WeatherCondition;
import edu.mdu.smartbrew.service.AuthenticationService;
import edu.mdu.smartbrew.service.LocalLlmBaristaService;
import edu.mdu.smartbrew.service.MoodAnalyzerService;
import edu.mdu.smartbrew.service.PaymentAndReceiptService;
import edu.mdu.smartbrew.service.SmartBrewController;

import java.util.List;
import java.util.Set;

/**
 * Dependency-free automated verification suite testing all 10 SmartBrew AI functionalities
 * and critical safety/privacy/offline edge cases.
 */
public class SmartBrewTestSuite {
    private int passed = 0;
    private int failed = 0;

    /**
     * Purpose: Executes all verification tests and exits with non-zero code if any assertion fails.
     *
     * @param args Expected input: unused CLI arguments.
     */
    public static void main(String[] args) {
        SmartBrewTestSuite suite = new SmartBrewTestSuite();
        suite.runAll();
        System.out.printf("%nTest Summary: %d passed, %d failed.%n", suite.passed, suite.failed);
        if (suite.failed > 0) {
            System.exit(1);
        }
    }

    /**
     * Purpose: Runs each functionality test case in sequence.
     */
    public void runAll() {
        testF1AccountRegistrationNfcAndLockout();
        testF2AllergenFlagging();
        testF3MenuCategoriesAndDepletionBlocking();
        testF4RealTimeCustomization();
        testF5SavedRecipesAndOneTouchOrder();
        testF6RecommendationsAndMenuReordering();
        testF7InMemoryMoodAndModularLocalLlm();
        testF8AndF9PaymentOfflineFallbackAndReceipts();
        testF10AdminSecurityRefillsOverflowAndDiagnostics();
    }

    /**
     * Purpose: Verifies F1 (registration, NFC tap login, and 3-attempt account lockout).
     */
    private void testF1AccountRegistrationNfcAndLockout() {
        SmartBrewController c = new SmartBrewController();
        UserProfile reg = c.registerAndSignIn("tester", "pw1", "NFC-9999", "t@mdu.se", 10.0);
        check("F1-register", reg != null && c.getActiveUser() == reg);
        c.logoutUser();
        check("F1-nfc-login", c.loginWithNfc("NFC-9999").success());
        c.logoutUser();
        c.loginWithCredentials("tester", "bad");
        c.loginWithCredentials("tester", "bad");
        AuthenticationService.LoginResult locked = c.loginWithCredentials("tester", "bad");
        check("F1-lockout-after-3", !locked.success() && reg.isLocked());
        check("F1-nfc-blocked-when-locked", !c.loginWithNfc("NFC-9999").success());
    }

    /**
     * Purpose: Verifies F2 (allergen profile saving and automatic flagging across milk switches).
     */
    private void testF2AllergenFlagging() {
        SmartBrewController c = new SmartBrewController();
        c.loginWithNfc("NFC-1001"); // alex has DAIRY allergen
        Beverage latte = c.getMenuService().findBeverageById("B2");
        Set<Allergen> dairyWarn = c.getAllergenWarnings(latte, latte.createDefaultCustomization());
        check("F2-dairy-flagged", dairyWarn.contains(Allergen.DAIRY));

        BeverageCustomization oat = new BeverageCustomization(
                MilkType.OAT_MILK, CoffeeStrength.MEDIUM, Temperature.HOT, SyrupType.NONE, 0);
        Set<Allergen> oatWarn = c.getAllergenWarnings(latte, oat);
        check("F2-oat-clears-dairy", !oatWarn.contains(Allergen.DAIRY));
    }

    /**
     * Purpose: Verifies F3 (category filtering, nutrition lookup, and depleted ingredient blocking).
     */
    private void testF3MenuCategoriesAndDepletionBlocking() {
        SmartBrewController c = new SmartBrewController();
        List<Beverage> milkDrinks = c.browseCategory(BeverageCategory.MILK_BASED);
        check("F3-category-count", milkDrinks.size() == 2);
        Beverage latte = c.getMenuService().findBeverageById("B2");
        c.getMaintenanceService().setIngredientAmount("WHOLE_MILK", 50);
        check("F3-depleted-blocked", !c.isBeverageAvailable(latte, latte.createDefaultCustomization()));
        check("F3-missing-reported", c.getMissingIngredients(latte, latte.createDefaultCustomization())
                .contains("Whole Dairy Milk"));
    }

    /**
     * Purpose: Verifies F4 (real-time price and nutritional recalculation on customization).
     */
    private void testF4RealTimeCustomization() {
        SmartBrewController c = new SmartBrewController();
        Beverage latte = c.getMenuService().findBeverageById("B2");
        NutritionSummary base = c.calculateSummary(latte, latte.createDefaultCustomization());
        BeverageCustomization custom = new BeverageCustomization(
                MilkType.OAT_MILK, CoffeeStrength.EXTRA_SHOT, Temperature.EXTRA_HOT, SyrupType.VANILLA, 2);
        NutritionSummary updated = c.calculateSummary(latte, custom);
        check("F4-price-increases", updated.getTotalPrice() > base.getTotalPrice());
        check("F4-caffeine-increases", updated.getCaffeineMg() > base.getCaffeineMg());
        check("F4-sugar-increases", updated.getSugarGrams() > base.getSugarGrams());
    }

    /**
     * Purpose: Verifies F5 (saving, renaming, and one-touch ordering custom recipes).
     */
    private void testF5SavedRecipesAndOneTouchOrder() {
        SmartBrewController c = new SmartBrewController();
        c.loginWithNfc("NFC-2002"); // maya
        Beverage mocha = c.getMenuService().findBeverageById("B6");
        BeverageCustomization custom = new BeverageCustomization(
                MilkType.SOY_MILK, CoffeeStrength.STRONG, Temperature.HOT, SyrupType.CARAMEL, 1);
        SavedRecipe r = c.saveRecipe("Soy Mocha", mocha, custom);
        c.modifySavedRecipe(r, "Power Soy Mocha", null);
        check("F5-recipe-saved-renamed", r != null && "Power Soy Mocha".equals(r.getRecipeName()));
        PaymentAndReceiptService.CheckoutOutcome out = c.checkout(
                c.resolveRecipeBeverage(r), r.getCustomization(),
                PaymentMethod.PREPAID_EMPLOYEE_CARD, ReceiptMethod.NONE, null);
        check("F5-one-touch-checkout", out.approved());
    }

    /**
     * Purpose: Verifies F6 (context-aware recommendations, dynamic reordering, and offline weather fallback).
     */
    private void testF6RecommendationsAndMenuReordering() {
        SmartBrewController c = new SmartBrewController();
        c.setCurrentTime(TimeOfDay.AFTERNOON);
        c.setCurrentWeather(WeatherCondition.HOT_SUNNY);
        List<RecommendationResult> hotRanked = c.getRecommendedMenu();
        check("F6-hot-weather-iced-top",
                hotRanked.get(0).getBeverage().getDefaultTemperature() == Temperature.ICED);

        c.setNetworkOnline(false);
        List<RecommendationResult> offlineRanked = c.getRecommendedMenu();
        check("F6-offline-fallback-still-ranks", !offlineRanked.isEmpty() && offlineRanked.get(0).isHighlighted());
    }

    /**
     * Purpose: Verifies F7 (in-memory mood buffer wiping and modular Local LLM NL translation).
     */
    private void testF7InMemoryMoodAndModularLocalLlm() {
        SmartBrewController c = new SmartBrewController();
        MoodAnalyzerService.MoodRecommendation mood = c.scanMoodInMemory("TIRED");
        check("F7-mood-tired", mood.mood() == MoodState.TIRED && mood.bufferCleared());
        check("F7-ram-wiped", c.getMoodAnalyzerService().isLastBufferWiped());

        LocalLlmBaristaService.LlmDrinkTranslation nl =
                c.askLocalLlmBarista("Give me something sweet with a kick, but low on dairy");
        check("F7-llm-low-dairy-oat", nl != null && nl.customization().getMilkType() == MilkType.OAT_MILK);
        check("F7-llm-kick-strong", nl != null && nl.customization().getCoffeeStrength() == CoffeeStrength.STRONG);
        check("F7-llm-sweet-syrup", nl != null && nl.customization().getSyrupShots() >= 1);

        c.getLlmBaristaService().setEnabled(false);
        check("F7-llm-modular-disable", c.askLocalLlmBarista("sweet coffee") == null);
    }

    /**
     * Purpose: Verifies F8 & F9 (online/offline payments, transaction log, QR code and email receipts).
     */
    private void testF8AndF9PaymentOfflineFallbackAndReceipts() {
        SmartBrewController c = new SmartBrewController();
        c.loginWithNfc("NFC-1001");
        Beverage espresso = c.getMenuService().findBeverageById("B1");
        BeverageCustomization def = espresso.createDefaultCustomization();

        PaymentAndReceiptService.CheckoutOutcome qrTx = c.checkout(
                espresso, def, PaymentMethod.APPLE_PAY, ReceiptMethod.QR_CODE, null);
        check("F8-apple-pay-online", qrTx.approved());
        check("F9-qr-generated", qrTx.receiptOutput().contains("SMARTBREW://receipt"));

        c.setNetworkOnline(false);
        PaymentAndReceiptService.CheckoutOutcome walletOffline = c.checkout(
                espresso, def, PaymentMethod.GOOGLE_PAY, ReceiptMethod.NONE, null);
        check("F8-wallet-blocked-offline", !walletOffline.approved());

        PaymentAndReceiptService.CheckoutOutcome emvOffline = c.checkout(
                espresso, def, PaymentMethod.EMV_CARD, ReceiptMethod.EMAIL, null);
        check("F8-emv-queued-offline", emvOffline.approved() && !emvOffline.transaction().isSynced());
        check("F9-email-recorded", c.getPaymentService().getSimulatedEmailInbox().size() == 1);

        int synced = c.setNetworkOnline(true);
        check("F8-offline-synced", synced == 1 && emvOffline.transaction().isSynced());
    }

    /**
     * Purpose: Verifies F10 (admin auth, refills, waste overflow halt & recovery, and fault event logs).
     */
    private void testF10AdminSecurityRefillsOverflowAndDiagnostics() {
        SmartBrewController c = new SmartBrewController();
        check("F10-bad-pin-denied", !c.enterAdminMode("PIN", "1111"));
        check("F10-nfc-master-granted", c.enterAdminMode("NFC", "NFC-MASTER-99"));

        c.getMaintenanceService().setIngredientAmount("WHOLE_MILK", 0);
        Beverage latte = c.getMenuService().findBeverageById("B2");
        check("F10-milk-depleted", !c.isBeverageAvailable(latte, latte.createDefaultCustomization()));
        c.getMaintenanceService().refillIngredient("WHOLE_MILK");
        check("F10-milk-refilled", c.isBeverageAvailable(latte, latte.createDefaultCustomization()));

        c.getMaintenanceService().simulateBinLevels(2000, 100);
        check("F10-overflow-halts", c.getMaintenanceService().isMachineHalted());
        c.getMaintenanceService().emptyWasteAndGroundBins();
        check("F10-empty-resumes", !c.getMaintenanceService().isMachineHalted());

        c.getMaintenanceService().triggerFault("ERR_HEATER", "Water Heater Fault");
        check("F10-fault-halts-and-logs", c.getMaintenanceService().isMachineHalted()
                && c.getMaintenanceService().getDiagnosticLogs().stream()
                .anyMatch(e -> "Water Heater Fault".equals(e.getMessage())));
    }

    /**
     * Purpose: Evaluates a single boolean test assertion and prints PASS/FAIL status.
     *
     * @param name      Expected input: short descriptive test identifier.
     * @param condition Expected input: boolean condition expected to be true.
     */
    private void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
