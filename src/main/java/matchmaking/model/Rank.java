package matchmaking.model;

import matchmaking.config.MatchmakingConfig;

/**
 * Represents a player's visible rank and its associated base Skill Rating (SR).
 * <p>
 * Ranks are grouped into three tiers for matchmaking purposes:
 *   - Low (tier 0): Iron, Bronze, Silver
 *   - Mid (tier 1): Gold, Platinum, Emeral
 *   - High (tier 2): Amethyst, Ruby, Diamond
 * <p>
 * The rank gap (how far a player can stretch when finding candidates) is
 * determined by tier but compared against rank ordinals.
 */
public enum Rank {

    IRON (1000, 0),
    BRONZE (1200, 0),
    SILVER (1400, 0),
    GOLD (1600, 1),
    PLATINUM (1800, 1),
    EMERALD (2000, 1),
    AMETHYST (2200, 2),
    RUBY (2400, 2),
    DIAMOND (2600, 2);

    /** Base Skill Rating assocaited with this rank. */
    private final int baseSR;

    /** Tier classification: 0 = Low, 1 = Mid, 2 = High. */
    private final int tier;

    Rank(int baseSR, int tier) {
        this.baseSR = baseSR;
        this.tier = tier;
    }

    // Getters

    public int getBaseSR() {
        return baseSR;
    }

    public int getTier() {
        return tier;
    }

    /**
     * Returns the maximum rank gap allowed for a player at this rank.
     */
    public int getRankGap() {
        return switch (tier) {
            case 2 -> MatchmakingConfig.HIGH_RANK_GAP;
            case 1 -> MatchmakingConfig.MID_RANK_GAP;
            default -> MatchmakingConfig.LOW_RANK_GAP;
        };
    }

    /**
     * Returns a display-friendly version of the rank name.
     * e.g. IRON -> "Iron", DIAMOND -> "Diamond"
     */
    @Override
    public String toString() {
        String name = name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}