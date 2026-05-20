package matchmaking.engine;

import matchmaking.config.MatchmakingConfig;
import matchmaking.model.Match;
import matchmaking.model.Player;
import matchmaking.model.Team;
import matchmaking.queue.MatchmakingQueue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core matchmaking logic for forming matches from a queue of players
 * <p>
 * For each match attempt, the longest waiting player is used as the seed.
 * A candidate pool is built around the seed using rank and SR eligibility rules.
 * Candidates are sorted by absolute SR and split into two teams using a snake draft,
 * which produces the most balanced possible teams from the selected pool.
 * The match is accepted if the team SR difference is withing the allowed threshold.
 */
public class Matchmaker {
    
    /**
     * Attempts to form a single match from the current queue.
     * Iterates through players by wait time as seeds until a valid match is found.
     * If no valid match can be formed, returns null.
     * 
     * @param queue the matchmaking queue
     * @return a completed Match, or null if no valid match could be formed
     */
    public static Match attemptMatch(MatchmakingQueue queue) {
        List<Player> snapshot = new ArrayList<>(queue.getAllPlayers());

        for (Player seed : snapshot) {
            List<Player> candidates = buildCandidatePool(seed, queue);
            List<Player> selected = pickTopCandidates(seed, candidates, MatchmakingConfig.PLAYERS_PER_MATCH - 1);

            if (selected.size() < MatchmakingConfig.PLAYERS_PER_MATCH - 1) continue;

            selected.add(seed);

            List<Team> teams = splitTeams(selected);
            Match match = new Match(teams.get(0), teams.get(1));

            if (match.isBalanced()) {
                queue.removePlayers(selected);
                return match;
            }
        }

        return null;
    }

    /**
     * Builds a pool of players eligible to match with the seed,
     * based on rank distance and dynamic SR gap rules.
     * 
     * @param seed the seed player
     * @param queue the matchmaking queue
     * @return list of eligible candidate players
     */
    private static List<Player> buildCandidatePool(Player seed, MatchmakingQueue queue) {
        List<Player> pool = new ArrayList<>();
        for (Player candidate : queue.getAllPlayers()) {
            if (candidate.equals(seed)) continue;
            if (MatchmakingUtils.isEligible(seed, candidate)) {
                pool.add(candidate);
            }
        }
        return pool;
    }

    /**
     * Selects the top N candidates whose SR is closest to the seed's SR.
     * This keeps the lobby skill range as tight as possbile.
     * 
     * @param seed the seed player
     * @param candidates the eligible candidate pool
     * @param n number of candidates to select
     * @return the N closest candidates by SR distance from seed
     */
    private static List<Player> pickTopCandidates(Player seed, List<Player> candidates, int n) {
        candidates.sort(Comparator.comparingDouble(p ->
            Math.abs(p.getSkillRating() - seed.getSkillRating())
        ));
        return new ArrayList<>(candidates.subList(0, Math.min(n, candidates.size())));
    }

    /**
     * Splits the players into two balanced teams using a snake draft on absolute SR.
     * <p>
     * Players are first sorted by SR, then assigned in a snake pattern:
     *   Sort order:  1st  2nd  3rd  4th  5th  6th  7th  8th  9th  10th
     *   Assignment:   A    B    B    A    A    B    B    A    A    B
     * <p>
     * This ensures the highest and lowest SR players are never on the same team,
     * and SR is distributed as evenly as possible between both sides.
     * 
     * @param players the full list of players forming the match
     * @return a list containing exactly two teams
     */
    private static List<Team> splitTeams(List<Player> players) {
        players.sort(Comparator.comparingDouble(Player::getSkillRating));

        Team teamA = new Team();
        Team teamB = new Team();

        for (int i = 0; i < players.size(); i++) {
            int round = i / 2;
            boolean evenRound = round % 2 == 0;
            boolean firstInPair = i % 2 == 0;

            if (evenRound) {
                if (firstInPair) teamA.addPlayer(players.get(i));
                else teamB.addPlayer(players.get(i));
            } else {
                if (firstInPair) teamB.addPlayer(players.get(i));
                else teamA.addPlayer(players.get(i));
            }
        }

        List<Team> teams = new ArrayList<>();
        teams.add(teamA);
        teams.add(teamB);
        return teams;
    }
}
