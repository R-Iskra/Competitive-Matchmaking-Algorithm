package matchmaking.model;

import matchmaking.config.MatchmakingConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a formed match between two teams.
 * Provides statistics for evaluating match quality.
 */
public class Match {
    
    private final Team teamA;
    private final Team teamB;
    private final List<Player> allPlayers;

    /**
     * Constructs a match from two teams.
     * 
     * @param teamA first team
     * @param teamB second team
     * @throws IllegalArgumentException if either team does not have exaclty TEAM_SIZE players
     */
    public Match(Team teamA, Team teamB) {
        if (teamA.getPlayers().size() != MatchmakingConfig.TEAM_SIZE ||
            teamB.getPlayers().size() != MatchmakingConfig.TEAM_SIZE) {
            throw new IllegalArgumentException(
                "Each team must have exactly " + MatchmakingConfig.TEAM_SIZE + " players"
            );
        }
        this.teamA = teamA;
        this.teamB = teamB;
        this.allPlayers = new ArrayList<>();
        this.allPlayers.addAll(teamA.getPlayers());
        this.allPlayers.addAll(teamB.getPlayers());
    }

    // Getters

    public Team getTeamA() {
        return teamA;
    }

    public Team getTeamB() {
        return teamB;
    }

    /** Returns a copy of all players in the match. */
    public List<Player> getAllPlayers() {
        return new ArrayList<>(allPlayers);
    }

    /** Returns the average SR across all players in the match. */
    public double getAverageSR() {
        if (allPlayers.isEmpty()) return 0;
        double sum = 0;
        for (Player p : allPlayers) sum += p.getSkillRating();
        return sum / allPlayers.size();
    }

    /**
     * Returns the SR difference between the two teams' averages.
     * This is the primary measure of match fairness.
     */
    public double getTeamSRDiff() {
        return Math.abs(teamA.getAverageSR() - teamB.getAverageSR());
    }

    /**
     * Returns the SR spread across all players in the match.
     * This measures how wide the skill range is within the lobby.
     */
    public double getLobbySpread() {
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Player p : allPlayers) {
            double sr = p.getSkillRating();
            if (sr < min) min = sr;
            if (sr > max) max = sr;
        }
        return max - min;
    }

    /** Returns true if the team SR difference is within the allowed threshold. */
    public boolean isBalanced() {
        return getTeamSRDiff() <= MatchmakingConfig.MAX_TEAM_SR_DIFF;
    }

    @Override
    public String toString() {
        return String.format("Match{teamA=%s, teamB=%s, teamSRDiff=%.2f, lobbySpread=%.2f}",
            teamA, teamB, getTeamSRDiff(), getLobbySpread());
    }
}
