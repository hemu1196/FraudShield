#!/usr/bin/env bash
set -e

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
cd "$DIR/../backend"

echo "================================================================="
echo "  FRAUDSHIELD: REAL-TIME ENGINE BENCHMARK SUITE (100,000 TX)    "
echo "================================================================="
./mvnw test -Dtest=EngineBenchmarkRunnerTest,AlgorithmBenchmarkTest
