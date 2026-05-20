## v1.0 - Baseline (Linear Scan)
Algorithm: Linear candidate pool scan

**Note:** 1M result is from a single simulation run due to the time required to complete  

Std dev for 1M is from that single run; 10k and 100k std devs are the worst observed across 10 runs.

| Players | Avg Match Time | Max Match Time | Std Dev |
|---|---|---|---|
| 10,000 | 0.46 ms | 10.04 ms | .6414 ms |
| 100,000 | 5.74 ms | 127 ms | 3.8581 ms |
| 1,000,000 | 88.77 ms | 751.18 ms | 51.36 ms |