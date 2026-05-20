package matchmaking;

import matchmaking.config.MatchmakingConfig;
import matchmaking.engine.Matchmaker;
import matchmaking.logging.MatchLogger;
import matchmaking.model.Match;
import matchmaking.model.Player;
import matchmaking.model.Rank;
import matchmaking.queue.MatchmakingQueue;

import java.util.Random;

/**
 * Entry point for the matchmaking stress test.
 * <p>
 * Simulates a batch matchmaking scenerio by generating a large pool of players,
 * running the matchmaking loop, and logging results to a file.
 * Not designed for real-time matchmaking - see README for limitations.
 */
public class Main {
    
    // Rank probabilities modeled after a typical competitive game distribution
    // Each value is the probability for that rank. Must sum to 1.0.
    private static final double[] RANK_PROBABILITIES = {
        0.15, // IRON
        0.25, // BRONZE
        0.20, // SILVER
        0.15, // GOLD
        0.10, // PLATINUM
        0.08, // EMERALD
        0.04, // AMETHYST
        0.02, // RUBY
        0.01, // DIAMOND
    };

    private static final double[] CUMULATIVE_PROBS = computeCumulative(RANK_PROBABILITIES);

    public static void main(String[] args) {
        // Stress test configuration
        int playerCount = 100_000;
        int testRuns = 10;
        String logFilePath = "matchmaking_log100k.txt";
        boolean detailedLogging = false;

        Random rand = new Random();

        for (int run = 1; run <= testRuns; run++) {
            MatchLogger logger = new MatchLogger(logFilePath, detailedLogging);
            logger.logSimulationStart(run);

            // Populate queue
            MatchmakingQueue queue = new MatchmakingQueue();
            for (int i = 1; i <= playerCount; i++) {
                Rank rank = pickRank(rand);
                double sr = rank.getBaseSR() + (rand.nextInt(401) - 200);
                queue.addPlayer(new Player("player" + i, rank, sr));
            }

            logger.logInitialQueue(queue);

            // Run matchmaking loop
            long startTime = System.currentTimeMillis();
            while (queue.size() >= MatchmakingConfig.PLAYERS_PER_MATCH) {
                System.out.print("\rPlayers left in queue: " + queue.size() + "          ");
                System.out.flush();

                long matchStart = System.nanoTime();
                Match match = Matchmaker.attemptMatch(queue);
                long matchEnd = System.nanoTime();

                if (match == null) break;
                logger.logMatchFormed(match, matchEnd - matchStart);
            }
            System.out.println();
            long totalTimeMs = System.currentTimeMillis() - startTime;

            logger.logEndingQueue(queue);
            logger.logUnmatchablePlayers(queue.getAllPlayers());
            logger.logSimulationSummary(totalTimeMs);
            logger.close();
        }
    }

    // ------------------------------
    // Private helpers
    // ------------------------------

    // Picks a rank from the weighted probability distribution
    private static Rank pickRank(Random random) {
        double r = random.nextDouble();
        for (int i = 0; i < CUMULATIVE_PROBS.length; i++) {
            if (r < CUMULATIVE_PROBS[i]) return Rank.values()[i];
        }
        return Rank.DIAMOND;
    }

    // Computes a cumulative sum array from a probaility array
    private static double[] computeCumulative(double[] probs) {
        double[] cum = new double[probs.length];
        cum[0] = probs[0];
        for (int i = 1; i < probs.length; i++) {
            cum[i] = cum[i - 1] + probs[i];
        }
        return cum;
    }
}
