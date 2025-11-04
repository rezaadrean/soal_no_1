#!/usr/bin/env bash
set -euo pipefail
docker exec -it kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic enriched-orders --from-beginning --timeout-ms 10000
