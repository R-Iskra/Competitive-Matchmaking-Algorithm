package matchmaking.engine;

import matchmaking.config.MatchmakingConfig;
import matchmaking.model.Player;

/**
 * Utility methods for matchmaking calculations.
 * Includes SR gap calculations and candidate eligibility checks.
 */
public final class MatchmakingUtils {
    
    private MatchmakingUtils() {}

    /**
     * Calculates the dynamic SR gap allowed for a seed player based on their wait time.
     * The gap grows over time to reduce queue starvation, but is capped at MAX_SR_GAP.
     * 
     * @param seed the seed player
     * @return the current allowed SR difference for matching candidates
     */
    public static double allowedSRGap(Player seed) {
        long waitSeconds = (System.currentTimeMillis() - seed.getJoinTime()) / 1000;
        double gap = MatchmakingConfig.BASE_SR_GAP + MatchmakingConfig.SR_GROWTH_RATE * waitSeconds;
        return Math.min(gap, MatchmakingConfig.MAX_SR_GAP);
    }

    /**
     * Determines whether a candidate is eligible to match with the seed player.
     * Eligibility requires both conditions to be true:
     *   1. Rank ordinal distance is within the seed's allowed rank gap
     *   2. SR difference is within the seed's dynamic allowed SR gap
     * 
     * @param seed the seed player
     * @param candidate the player being evaluated
     * @return true if the candidate is eligible to match with the seed
     */
    public static boolean isEligible(Player seed, Player candidate) {
        int rankDistance = Math.abs(seed.getRank().ordinal() - candidate.getRank().ordinal());
        double srDiff = Math.abs(seed.getSkillRating() - candidate.getSkillRating());

        return rankDistance <= seed.getRank().getRankGap()
            && srDiff <= allowedSRGap(seed);
    }
}
