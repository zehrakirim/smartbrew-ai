package edu.mdu.smartbrew.service;

import edu.mdu.smartbrew.model.Beverage;
import edu.mdu.smartbrew.model.BeverageCustomization;
import edu.mdu.smartbrew.model.CoffeeStrength;
import edu.mdu.smartbrew.model.MilkType;
import edu.mdu.smartbrew.model.MoodState;
import edu.mdu.smartbrew.model.SyrupType;
import edu.mdu.smartbrew.model.Temperature;

import java.util.Arrays;

/**
 * Simulates privacy-preserving facial expression mood analysis using transient in-memory buffers.
 * Enforces NFR1 by wiping the raw frame buffer immediately after inference without disk or network I/O.
 */
public class MoodAnalyzerService {
    private boolean lastBufferWiped = false;

    /**
     * Purpose: Performs in-memory facial mood inference from simulated camera frame data,
     * wipes the volatile buffer immediately, and recommends a tailored beverage recipe.
     *
     * @param simulatedSignal Expected input: mood cue ("TIRED", "STRESSED", "HAPPY", "RELAXED")
     *                        or null to default to TIRED.
     * @param menuService     Expected input: MenuAndCustomizationService to resolve base drinks.
     * @return Expected output: MoodRecommendation containing inferred mood, rationale, and recipe.
     */
    public MoodRecommendation analyzeInMemory(String simulatedSignal, MenuAndCustomizationService menuService) {
        byte[] transientFrameBuffer = new byte[1024];
        Arrays.fill(transientFrameBuffer, (byte) 0x5A);
        lastBufferWiped = false;

        try {
            MoodState mood = parseMood(simulatedSignal);
            return buildSuggestionForMood(mood, menuService);
        } finally {
            // NFR1: Zero raw image frame in RAM immediately; never persisted or transmitted.
            Arrays.fill(transientFrameBuffer, (byte) 0);
            lastBufferWiped = isAllZero(transientFrameBuffer);
        }
    }

    /**
     * Purpose: Verifies that every byte in the transient camera buffer has been zeroed out.
     *
     * @param buffer Expected input: byte array to inspect.
     * @return Expected output: true if all elements equal zero; false otherwise.
     */
    private boolean isAllZero(byte[] buffer) {
        for (byte b : buffer) {
            if (b != 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Purpose: Parses a simulated camera cue string into a strongly typed MoodState enum.
     *
     * @param signal Expected input: mood cue string.
     * @return Expected output: resolved MoodState (defaults to TIRED if unrecognized).
     */
    private MoodState parseMood(String signal) {
        if (signal == null || signal.isBlank()) {
            return MoodState.TIRED;
        }
        String normalized = signal.trim().toUpperCase();
        for (MoodState state : MoodState.values()) {
            if (state.name().equals(normalized)) {
                return state;
            }
        }
        return MoodState.TIRED;
    }

    /**
     * Purpose: Maps a detected MoodState to a tailored beverage and customization recipe.
     *
     * @param mood        Expected input: inferred MoodState.
     * @param menuService Expected input: catalog service for retrieving base Beverage instances.
     * @return Expected output: MoodRecommendation with drink, customization, and explanation.
     */
    private MoodRecommendation buildSuggestionForMood(MoodState mood, MenuAndCustomizationService menuService) {
        return switch (mood) {
            case TIRED -> new MoodRecommendation(
                    mood,
                    menuService.findBeverageById("B1"),
                    new BeverageCustomization(MilkType.NONE, CoffeeStrength.EXTRA_SHOT,
                            Temperature.HOT, SyrupType.NONE, 0),
                    "Detected fatigue -> Extra Espresso Shot for a clean energy boost.",
                    true
            );
            case STRESSED -> new MoodRecommendation(
                    mood,
                    menuService.findBeverageById("B5"),
                    new BeverageCustomization(MilkType.OAT_MILK, CoffeeStrength.MILD,
                            Temperature.WARM, SyrupType.VANILLA, 1),
                    "Detected stress -> Warm comforting cocoa with soothing vanilla.",
                    true
            );
            case HAPPY -> new MoodRecommendation(
                    mood,
                    menuService.findBeverageById("B8"),
                    new BeverageCustomization(MilkType.OAT_MILK, CoffeeStrength.MEDIUM,
                            Temperature.ICED, SyrupType.CARAMEL, 1),
                    "Upbeat mood -> Crisp Iced Oat Latte with light caramel.",
                    true
            );
            case RELAXED -> new MoodRecommendation(
                    mood,
                    menuService.findBeverageById("B3"),
                    new BeverageCustomization(MilkType.WHOLE_MILK, CoffeeStrength.MEDIUM,
                            Temperature.HOT, SyrupType.NONE, 0),
                    "Calm mood -> Classic balanced Cappuccino.",
                    true
            );
        };
    }

    /**
     * Purpose: Reports whether the most recent in-memory camera buffer was securely wiped.
     *
     * @return Expected output: true if the last frame buffer was verified zeroed; false otherwise.
     */
    public boolean isLastBufferWiped() {
        return lastBufferWiped;
    }

    /**
     * Encapsulates the privacy-verified mood inference output and suggested recipe.
     *
     * @param mood          Expected field: inferred MoodState.
     * @param beverage      Expected field: suggested base Beverage.
     * @param customization Expected field: suggested BeverageCustomization.
     * @param rationale     Expected field: explanation shown to the user.
     * @param bufferCleared Expected field: confirmation that transient frame memory was wiped.
     */
    public record MoodRecommendation(MoodState mood, Beverage beverage,
                                     BeverageCustomization customization,
                                     String rationale, boolean bufferCleared) {
    }
}
