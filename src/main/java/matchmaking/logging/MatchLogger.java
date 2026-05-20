package matchmaking.logging;

import matchmaking.model.Match;
import matchmaking.model.Player;
import matchmaking.model.Rank;
import matchmaking.queue.MatchmakingQueue;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Handles logging of matchmaking simulation events to console and file.
// Supports summary and detailed logging modes.
public class MatchLogger {
    
    private final PrintWriter writer;
    private final boolean detailedLogging;
    private final List<Long> matchTimesNs = new ArrayList<>();

    private int matchesMade = 0;
    private long totalMatchTimeNs = 0;
    private long maxMatchTimeNs = 0;

    public MatchLogger(String logFilePath, boolean detailedLogging) {
        this.detailedLogging = detailedLogging;
        PrintWriter tempWriter = null;
        try {
            tempWriter = new PrintWriter(new FileWriter(logFilePath, true));
        } catch (IOException e) {
            System.err.println("Failed to open log file: " + e.getMessage());
        }
        this.writer = tempWriter;
    }

    public void logSimulationStart(int run) {
        log("\n=== Simulation Run " + run + " ===");
    }

    public void logInitialQueue(MatchmakingQueue queue) {
        log("\n--- Initial Queue ---");
        log("Queue size: " + queue.size());
        logRankDistribution(queue);
    }

    public void logMatchFormed(Match match, long matchTimeNs) {
        matchesMade++;
        totalMatchTimeNs += matchTimeNs;
        maxMatchTimeNs = Math.max(maxMatchTimeNs, matchTimeNs);
        matchTimesNs.add(matchTimeNs);

        if (detailedLogging) {
            log(String.format("Match formed: %s | Time: %.4f ms", match, matchTimeNs/ 1_000_000.0));
        }
    }

    public void logEndingQueue(MatchmakingQueue queue) {
        log("\n--- Ending Queue ---");
        log("Queue size: " + queue.size());
        logRankDistribution(queue);
    }

    public void logUnmatchablePlayers(List<Player> players) {
        if (players.isEmpty()) return;
        log("\n--- Unmatchable Players ---");
        for (Player p : players) {
            log(String.format("%s | Rank: %s | SR: %.2f", p.getId(), p.getRank(), p.getSkillRating()));
        }
    }

    public void logSimulationSummary(long totalTimeMs) {
        log("\n=== Simulation Summary ===");
        log("Matches successfully made: " + matchesMade);
        log(String.format("Total time: %2fs", totalTimeMs / 1000.0));

        if (matchesMade > 0) {
            log(String.format("Avg time per match: %.4f ms", totalMatchTimeNs / 1_000_000.0 / matchesMade));
            log(String.format("Max time per match: %.4f ms", maxMatchTimeNs / 1_000_000.0));
            log(String.format("Std dev of match times: %.4f ms", computeStdDev(matchTimesNs)));
        }
    }

    public void close() {
        if (writer != null) {
            writer.flush();
            writer.close();
        }
    }

    // ------------------------------
    // Private helpers
    // ------------------------------

    private void log(String msg) {
        System.out.println(msg);
        if (writer != null) writer.println(msg);
    }

    private void logRankDistribution(MatchmakingQueue queue) {
        Map<Rank, Integer> counts = new EnumMap<>(Rank.class);
        for (Rank r : Rank.values()) counts.put(r, 0);
        for (Player p : queue.getAllPlayers()) {
            counts.merge(p.getRank(), 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder("Rank distribution: ");
        for (Rank r : Rank.values()) {
            sb.append(r).append(": ").append(counts.get(r)).append("  ");
        }
        log(sb.toString());
    }

    private double computeStdDev(List<Long> times) {
        int n = times.size();
        if (n == 0) return 0.0;
        double mean = times.stream().mapToLong(Long::longValue).average().orElse(0.0);
        double variance = times.stream()
                               .mapToDouble(t -> (t - mean) * (t - mean))
                               .sum() / n;
        return Math.sqrt(variance) / 1_000_000.0;
    }
}
