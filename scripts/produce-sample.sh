#!/usr/bin/env bash
set -euo pipefail
# Create topics
docker exec -it kafka kafka-topics --create --if-not-exists --topic orders --bootstrap-server localhost:9092 --replication-factor 1 --partitions 1 || true
docker exec -it kafka kafka-topics --create --if-not-exists --topic enriched-orders --bootstrap-server localhost:9092 --replication-factor 1 --partitions 1 || true

# send sample message
cat > scripts/sample.json <<'JSON'
{
  "orderId": "ORD-1001",
  "userId": "U-1",
  "currency": "IDR",
  "discountPct": 0.1,
  "createdAt": "2025-11-03T09:00:00+07:00",
  "items": [
    {"sku": "SKU-1", "qty": 2, "unitPrice": 50000},
    {"sku": "SKU-2", "qty": 1, "unitPrice": 125000}
  ]
}
JSON

docker exec -i kafka kafka-console-producer --bootstrap-server localhost:9092 --topic orders < scripts/sample.json
echo "Produced sample to 'orders'."
