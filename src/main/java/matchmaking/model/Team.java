package matchmaking.model;

import matchmaking.config.MatchmakingConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a team of players in a match.
 * Provides utility methods for managing players and calculating SR statistics.
 */
public class Team {

    private final List<Player> players;

    /** Creates an empty team. */
    public Team() {
        this.players = new ArrayList<>();
    }

    /**
     * Creates a team from an existing list of players.
     * 
     * @param players initial list of players
     * @throws IllegalArgumentException if the list exceeds TEAM_SIZE
     */
    public Team(List<Player> players) {
        if (players.size() > MatchmakingConfig.TEAM_SIZE) {
            throw new IllegalArgumentException(
                "Initial player list exceeds max team size of " + MatchmakingConfig.TEAM_SIZE
            );
        }
        this.players = new ArrayList<>(players);
    }

    /**
     * Adds a player to the team.
     * 
     * @param player the player to add
     * @throws IllegalStateException if the team is already full
     */
    public void addPlayer(Player player) {
        if (players.size() >= MatchmakingConfig.TEAM_SIZE) {
            throw new IllegalStateException("Team is already full");
        }
        players.add(player);
    }

    /**
     * Removes a player from the team.
     * 
     * @param player the player to remove
     */
    public void removePlayer(Player player) {
        players.remove(player);
    }

    /**
     * Returns a copy of the players on this team
     */
    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    /**
     * Returns the average SR of all players on the team.
     * Returns 0 if the team is empty.
     */
    public double getAverageSR() {
        if (players.isEmpty()) return 0;
        double sum = 0;
        for (Player p : players) sum += p.getSkillRating();
        return sum / players.size();
    }

    /**
     * Returns the highest SR on the team.
     * Retuns -Double.MAX_VALUE if the team is empty.
     */
    public double getMaxSR() {
        double max = -Double.MAX_VALUE;
        for (Player p : players) {
            if (p.getSkillRating() > max) max = p.getSkillRating();
        }
        return max;
    }

    /**
     * Returns the lowest SR on the team.
     * Returns Double.MAX_VALUE if the team is empty.
     */
    public double getMinSR() {
        double min = Double.MAX_VALUE;
        for (Player p : players) {
            if (p.getSkillRating() < min) min = p.getSkillRating();
        }
        return min;
    }

    /** Returns the difference between the highest and lowest SR on the team. */
    public double getSRSpread() {
        return getMaxSR() - getMinSR();
    }

    @Override
    public String toString() {
        return String.format("Team{players=%s, avgSR=%.2f}", players, getAverageSR());
    }
}
