package matchmaking.config;


public class MatchmakingConfig {
    // ------------------------------
    // Match settings
    // ------------------------------

    //** Number of players per team. */
    public static final int TEAM_SIZE = 5;

    /** Total players per match (always 2 teams). */
    public static final int  PLAYERS_PER_MATCH = TEAM_SIZE * 2;

    // ------------------------------
    // Skill Rating (SR) settings
    // ------------------------------

    /** Base SR difference allowed when forming a match. */
    public static final double BASE_SR_GAP = 200.0;

    /** SR added to the allowed gap per second spent in queue. */
    public static final double SR_GROWTH_RATE = 5.0;

    /** Hard cap on the allowed SR gap. */
    public static final double MAX_SR_GAP = 600.0;

    // ------------------------------
    // Team balance settings
    // ------------------------------

    //** Maximum allowed difference in average SR between the two teams */
    public static final double MAX_TEAM_SR_DIFF = 50.0;

    // ------------------------------
    // Rank gap settings
    //
    // Controls how many ranks away a seed player can reach when building
    // a candidate pool. Compared against rank ordinal distance.
    //
    // Example with RANK_GAP = 2:
    // IRON (ordinal 0) can reach up to SILVER (ordinal 2)
    // GOLD (ordinal 3) can reach up to EMERAL (ordinal 5)
    // ------------------------------

    /** Rank gap for players in the low tier (Iron, Bronze, Silver). */
    public static final int LOW_RANK_GAP = 2;

    //** Rank gap for players in the mid tier (Gold, Platinum, Emerald). */
    public static final int MID_RANK_GAP = 2;

    //** Rank gap for players in the high tier (Amethyst, Ruby, Diamond). */
    public static final int HIGH_RANK_GAP = 1;
}