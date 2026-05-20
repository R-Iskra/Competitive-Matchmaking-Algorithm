package matchmaking.model;

/**
 * Represents a player in the matchmaking system.
 * Holds the players visible rank, hidden skill rating (SR), and queue join time.
 */
public class Player {
    
    private final String id;
    private Rank rank;
    private double skillRating;
    private long joinTime;

    /**
     * Constructs a new Player with the given id, rank, and skill rating.
     * Join time is initialized to the current system time.
     * 
     * @param id unique player identifier
     * @param rank player's visible rank
     * @param skillRating player's hidden skill rating (MMR)
     */
    public Player(String id, Rank rank, double skillRating) {
        this.id = id;
        this.rank = rank;
        this.skillRating = skillRating;
        this.joinTime = System.currentTimeMillis();
    }

    // Getters

    public String getId() {
        return id;
    }

    public Rank getRank() {
        return rank;
    }

    public double getSkillRating() {
        return skillRating;
    }

    public long getJoinTime() {
        return joinTime;
    }

    // Setters

    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public void setSkillRating(double skillRating) {
        this.skillRating = skillRating;
    }

    /**
     * Resets the join time to now.
     */
    public void resetJoinTime() {
        this.joinTime = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return String.format("Player{id='%s', rank=%s, SR=%.2f}", id, rank, skillRating);
    }
}
