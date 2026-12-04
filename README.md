# StAEDI read benchmark (xlate/staedi#676)

`Bench.java` builds one X12 interchange in memory: one group and 20,000 850
transactions of 12 segments each (5,309,076 bytes, 1,840,040 events, no errors).
It reads every event with the default `EDIInputFactory`, 5 times to warm up and
10 timed times, and prints the median.

`run.sh` alternates a master jar and a branch jar in separate JVMs:

```
mvn -q -DskipTests package          # in each checkout
./run.sh master/target/staedi-*.jar branch/target/staedi-*.jar 11
```

Result on 2026-12-04, Temurin 25, AWS m7g.large (2 Graviton cores), master
a94ae94 against #676 at 1fa815c, 11 pairs: median of medians 451.4 ms on
master and 460.9 ms on the branch (+2.1%). Raw output is in `results-1fa815c.txt`.
