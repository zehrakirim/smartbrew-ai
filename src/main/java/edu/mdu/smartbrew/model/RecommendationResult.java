package edu.mdu.smartbrew.model;

/**
 * Pairs a catalog beverage with its context-aware recommendation score and explanation badge.
 */
public class RecommendationResult {
    private final Beverage beverage;
    private final int score;
    private final boolean highlighted;
    private final String reason;

    /**
     * Purpose: Constructs a RecommendationResult used to rank and highlight touchscreen menu items.
     *
     * @param beverage    Expected input: catalog Beverage object.
     * @param score       Expected input: calculated relevance score (0 to 100).
     * @param highlighted Expected input: true if this item should be visually highlighted on the UI.
     * @param reason      Expected input: short explanation for why this beverage scored well.
     */
    public RecommendationResult(Beverage beverage, int score, boolean highlighted, String reason) {
        this.beverage = beverage;
        this.score = score;
        this.highlighted = highlighted;
        this.reason = reason;
    }

    /**
     * Purpose: Returns the ranked beverage.
     *
     * @return Expected output: Beverage object.
     */
    public Beverage getBeverage() {
        return beverage;
    }

    /**
     * Purpose: Returns the calculated recommendation score.
     *
     * @return Expected output: integer score between 0 and 100.
     */
    public int getScore() {
        return score;
    }

    /**
     * Purpose: Indicates whether this drink should display a RECOMMENDED highlight badge.
     *
     * @return Expected output: true if highlighted; false otherwise.
     */
    public boolean isHighlighted() {
        return highlighted;
    }

    /**
     * Purpose: Returns the human-readable rationale for the recommendation score.
     *
     * @return Expected output: explanation string.
     */
    public String getReason() {
        return reason;
    }
}
