package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCategory;
import edu.mdu.smartbrew.model.RecommendationResult;
import edu.mdu.smartbrew.model.Temperature;
import edu.mdu.smartbrew.model.TimeOfDay;
import edu.mdu.smartbrew.model.TransactionRecord;
import edu.mdu.smartbrew.model.UserProfile;
import edu.mdu.smartbrew.model.WeatherCondition;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes personalized drink recommendation scores based on time of day, weather data,
 * and historical user purchases, dynamically reordering and highlighting touchscreen menu items.
 * Falls back gracefully to local time/history scoring when network connectivity is offline.
 */
public class RecommendationService {

    /**
     * Purpose: Generates a sorted list of RecommendationResult entries for the entire catalog.
     *
     * @param catalog       Expected input: full list of catalog Beverage items.
     * @param user          Expected input: logged-in UserProfile, or null for guest session.
     * @param timeOfDay     Expected input: current TimeOfDay context.
     * @param weather       Expected input: simulated WeatherCondition from external API.
     * @param networkOnline Expected input: true if weather API is reachable; false for offline fallback.
     * @return Expected output: list of RecommendationResult sorted descending by score.
     */
    public List<RecommendationResult> rankCatalog(List<Beverage> catalog, UserProfile user,
                                                  TimeOfDay timeOfDay, WeatherCondition weather,
                                                  boolean networkOnline) {
        Map<String, Integer> historyCounts = buildOrderFrequencyMap(user);
        List<RecommendationResult> results = new ArrayList<>();

        for (Beverage beverage : catalog) {
            int score = 40;
            List<String> reasons = new ArrayList<>();

            score += scoreByTime(beverage, timeOfDay, reasons);
            if (networkOnline && weather != null) {
                score += scoreByWeather(beverage, weather, reasons);
            }
            int priorOrders = historyCounts.getOrDefault(beverage.getId(), 0);
            if (priorOrders > 0) {
                int historyBoost = Math.min(25, priorOrders * 12);
                score += historyBoost;
                reasons.add("ordered " + priorOrders + "x before");
            }
            if (user != null && user.getPreferredMilk() == beverage.getDefaultMilk()) {
                score += 6;
            }

            int clamped = Math.max(0, Math.min(100, score));
            if (reasons.isEmpty()) {
                reasons.add(networkOnline ? "Popular house choice" : "Offline local pick");
            }
            boolean highlight = clamped >= 65;
            results.add(new RecommendationResult(beverage, clamped, highlight, String.join(", ", reasons)));
        }

        results.sort(Comparator.comparingInt(RecommendationResult::getScore).reversed()
                .thenComparing(r -> r.getBeverage().getName()));

        // Ensure top 2 items are highlighted when scores are modest (e.g., offline guest)
        List<RecommendationResult> finalResults = new ArrayList<>(results.size());
        for (int i = 0; i < results.size(); i++) {
            RecommendationResult r = results.get(i);
            boolean topPick = r.isHighlighted() || i < 2;
            finalResults.add(new RecommendationResult(r.getBeverage(), r.getScore(), topPick, r.getReason()));
        }
        return finalResults;
    }

    /**
     * Purpose: Counts how many times a user has previously ordered each beverage ID.
     *
     * @param user Expected input: UserProfile (may be null).
     * @return Expected output: map of beverage ID to purchase count.
     */
    private Map<String, Integer> buildOrderFrequencyMap(UserProfile user) {
        Map<String, Integer> counts = new HashMap<>();
        if (user == null) {
            return counts;
        }
        for (TransactionRecord tx : user.getOrderHistory()) {
            counts.merge(tx.getBeverageId(), 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Purpose: Applies time-of-day relevance scoring and records matching rationale.
     *
     * @param beverage  Expected input: Beverage being scored.
     * @param timeOfDay Expected input: current TimeOfDay.
     * @param reasons   Expected input: mutable list to append human-readable reasons.
     * @return Expected output: score delta contributed by time of day.
     */
    private int scoreByTime(Beverage beverage, TimeOfDay timeOfDay, List<String> reasons) {
        if (timeOfDay == TimeOfDay.MORNING && beverage.isUsesEspressoBeans()) {
            reasons.add("Morning energy");
            return beverage.getCategory() == BeverageCategory.ESPRESSO ? 22 : 16;
        }
        if (timeOfDay == TimeOfDay.AFTERNOON && beverage.getCategory() == BeverageCategory.COLD_BREW) {
            reasons.add("Afternoon pick-me-up");
            return 18;
        }
        if (timeOfDay == TimeOfDay.EVENING && !beverage.isUsesEspressoBeans()) {
            reasons.add("Evening caffeine-free");
            return 25;
        }
        if (timeOfDay == TimeOfDay.EVENING && beverage.getCategory() == BeverageCategory.MILK_BASED) {
            reasons.add("Smooth evening treat");
            return 10;
        }
        return 0;
    }

    /**
     * Purpose: Applies weather-based relevance scoring when external weather data is available.
     *
     * @param beverage Expected input: Beverage being scored.
     * @param weather  Expected input: active WeatherCondition.
     * @param reasons  Expected input: mutable list to append weather rationale.
     * @return Expected output: score delta contributed by weather context.
     */
    private int scoreByWeather(Beverage beverage, WeatherCondition weather, List<String> reasons) {
        if (weather == WeatherCondition.COLD_RAINY && beverage.getDefaultTemperature() != Temperature.ICED) {
            reasons.add("Warm for cold weather");
            return beverage.getCategory() == BeverageCategory.CHOCOLATE ? 24 : 18;
        }
        if (weather == WeatherCondition.HOT_SUNNY && beverage.getDefaultTemperature() == Temperature.ICED) {
            reasons.add("Refreshing for hot day");
            return 28;
        }
        if (weather == WeatherCondition.MILD_CLOUDY && beverage.getCategory() == BeverageCategory.MILK_BASED) {
            reasons.add("Cozy mild-day match");
            return 12;
        }
        return 0;
    }
}
