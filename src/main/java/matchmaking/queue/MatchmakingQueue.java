package matchmaking.queue;

import matchmaking.model.Player;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Manages players waiting for matchmaking.
 * Players are ordered by join time so the longest-waiting player is always prioritized.
 */
public class MatchmakingQueue {
    
    private final PriorityQueue<Player> queue;

    public MatchmakingQueue() {
        this.queue = new PriorityQueue<>(Comparator.comparingLong(Player::getJoinTime));
    }

    /**
     * Adds a player to the queue
     * 
     * @param player the player to add
     */
    public void addPlayer(Player player) {
        queue.add(player);
    }

    /**
     * Removes a list of players from the queue when a match is formed.
     * 
     * @param players the players to remove
     */
    public void removePlayers(List<Player> players) {
        queue.removeAll(players);
    }

    /** Returns the number of players currently in the queue. */
    public int size() {
        return queue.size();
    }

    /**
     * Returns a snapshot of all players in the queue, ordered by join time.
     * Used for iterating and building candidate pools without modifying the queue.
     */
    public List<Player> getAllPlayers() {
        return queue.stream()
                .sorted(Comparator.comparingLong(Player::getJoinTime))
                .toList();
    }
}
