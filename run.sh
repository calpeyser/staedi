#!/bin/bash
# Usage: ./run.sh <master.jar> <branch.jar> [pairs]
# Compiles Bench.java against the first jar, then runs master and branch
# in alternating JVMs. Each JVM prints the median of 10 timed passes
# after 5 warm-up passes (-Dwarm=N -Druns=N to change them).
set -e
BASE=$1; BRANCH=$2; PAIRS=${3:-11}
cd "$(dirname "$0")"
javac -cp "$BASE" Bench.java
for i in $(seq "$PAIRS"); do
  echo -n "master: "; java -Djava.util.logging.config.file=/dev/null -cp ".:$BASE" Bench
  echo -n "branch: "; java -Djava.util.logging.config.file=/dev/null -cp ".:$BRANCH" Bench
done
