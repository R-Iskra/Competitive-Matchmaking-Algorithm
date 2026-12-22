# Competitive Matchmaking Algorithm

A Java implementation of a skill-based matchmaking system inspired by competitive games like Valorant. Designed to form fair, balanced matches from a large pool of players using rank, hidden skill rating (SR), and queue wait time.

The entry point (`Main.java`) runs a configurable stress test - generating a large batch of players, running the matchmaking loop, and logging the results for analysis.

---

## How It Works

### Seeding
The longest-waiting player in the queue is selected as the seed for each match attempt. This prevents queue starvation and ensures no player waits indefinitely.

### Candidate Pool
A pool of eligible players is built around the seed using two eligibility rules:
- **Rank distance** - the candidate's rank must be within the seed's allowed rank gap (e.g. an Iron Player can reach up to Silver)
- **SR difference** - the candidate's hidden skill rating must be within the seed's dynamic SR gap

### Dynamic SR Gap
The allowed SR gap expands the longer a player waits in queue, trading match quality for reduced wait time. It is capped at `MAX_SR_GAP` to prevent extreme skill mismatches regardless of wait time.

### Team Formation
The closest SR candidates to the seed are selected to fill the match. Players are then sorted by absolute SR and split into two teams using a **snake draft**:

```
SR order:   1st   2nd   3rd   4th   5th   6th   7th   8th   9th   10th
Team:        A     B     B     A     A     B     B     A     A     B
```

This distributes SR as evenly as possible between both teams.

### Validation
The match is accepted if the difference in average SR between the two teams is within `MAX_TEAM_SR_DIFF`. If not, the next seed is tried.

---

## Project Structure

```
src/main/java/matchmaking/
├── Main.java # Stress test entry point
├── model/
│   ├── Rank.java # Rank enum with base SR and tier
│   ├── Player.java # Player data (rank, SR, join time)
│   ├── Team.java # Team with SR statistics
│   └── Match.java # Formed match with balance metrics
├── queue/
│   └── MatchmakingQueue.java # Priority queue ordered by wait time
├── engine/
│   ├── Matchmaker.java # Core matchmaking logic
│   └── MatchmakingUtils.java # SR gap and eligibility calculations
├── config/
│   └── MatchmakingConfig.java # All tunable constants
└── logging/
    └── MatchLogger.java # Console and file logging
```

---

## Getting Started

**Requirements:** Java 16 or higher

**With Maven:**
```bash
mvn compile
mvn exec:java
```

**Without Maven:**
```bash
mkdir bin
find src -name "*.java" | xargs javac -d bin
java -cp bin matchmaking.Main
```

**Output:** Results are logged to the console and written to a log file (default: `matchmaking_log100k.txt`).

---

## Configuration

All tunable parameters live in `MatchmakingConfig.java`:
| Constant | Default | Description |
|---|---|---|
| `TEAM_SIZE` | `5` | Players per team |
| `PLAYERS_PER_MATCH` | `10` | Total players per match |
| `BASE_SR_GAP` | `200` | Starting SR gap when a player joins the queue |
| `SR_GROWTH_RATE` | `5` | SR added to the gap per second in queue |
| `MAX_SR_GAP` | `600` | Hard cap on SR gap regardless of wait time |
| `MAX_TEAM_SR_DIFF` | `50` | Maximum allowed average SR difference between teams |
| `LOW_RANK_GAP` | `2` | Rank stretch for Iron, Bronze, Silver |
| `MID_RANK_GAP` | `2` | Rank stretch for Gold, Platinum, Emerald |
| `HIGH_RANK_GAP` | `1` | Rank stretch for Amethyst, Ruby, Diamond |

---

## Stress Test Options

Edit these variables at the top of `main()` in `Main.java`:

| Variable | Default | Description |
|---|---|---|
| `playerCount` | `100_000` | Number of players generated per run |
| `testRuns` | `10` | Number of simulation runs |
| `logFilePath` | `matchmaking_log100k.txt` | Output log file |
| `detailedLogging` | `false` | Log individual match details |

---

## Sample Output

```
=== Simulation Run 1 ===

--- Initial Queue ---
Queue size: 100000
Rank distribution: Iron: 14918  Bronze: 25126  Silver: 20147  Gold: 14851  Platinum: 9957  Emerald: 8064  Amethyst: 3946  Ruby: 1991  Diamond: 1000  

--- Ending Queue ---
Queue size: 10
Rank distribution: Iron: 0  Bronze: 0  Silver: 2  Gold: 2  Platinum: 0  Emerald: 2  Amethyst: 2  Ruby: 0  Diamond: 2  

--- Unmatchable Players ---
player87342 | Rank: Diamond | SR: 2693.00
player98496 | Rank: Emerald | SR: 2175.00
player98512 | Rank: Amethyst | SR: 2169.00
player98715 | Rank: Diamond | SR: 2693.00
player98878 | Rank: Silver | SR: 1506.00
player98965 | Rank: Emerald | SR: 2185.00
player99038 | Rank: Silver | SR: 1506.00
player99488 | Rank: Gold | SR: 1782.00
player99719 | Rank: Gold | SR: 1559.00
player99867 | Rank: Amethyst | SR: 2182.00

=== Simulation Summary ===
Matches successfully made: 9999
Total time: 51.683000s
Avg time per match: 5.1484 ms
Max time per match: 37.3731 ms
Std dev of match times: 3.0906 ms
```

---

## Performance
 
See [BENCHMARKS.md](BENCHMARKS.md) for full benchmark results across versions.
 
The current implementation uses a linear scan to build the candidate pool for each seed, giving O(N) per seed, O(N<sup>2</sup>) per match attempt, and O(N<sup>3</sup>) overall. This performs well at the 10,000 and 100,000 players. At 1,000,000 players the linear scan does not complete in a reasonable time, confirming the O(N<sup>3</sup>) and the need for more efficient candidate search.
 
A planned v2.0 will replace the linear scan with a `TreeMap` sorted by SR, reducing candidate lookup to O(log N) and overall complexity to O(N<sup>2</sup> log N).
 
---

## Limitations & Future Work

- **Batch processing only** - players are generated upfront. Real matchmaking handles a continuous dynamic queue.
- **Solo queue only** - party matchmaking requires treating premade groups as a unit and adjusting how teams are formed
- **No role/position awareness** - designed for a Valorant-style game where roles are not enforced. Role-based matchmaking (e.g. League of Legends) would require treating role composition as an additional eligibility constraint.
- **Performance** - see Performance section above.

---

## Dependencies

None. Built entirely with the Java standard library.
