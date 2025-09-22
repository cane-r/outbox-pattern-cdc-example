#!/bin/bash
set -e

CONNECT_URL="http://connect:8083/connectors";

echo "Registering order-outbox-connector..."
curl -X POST -H "Content-Type: application/json" \
     --data @/connectors/orders/order-outbox-connector.json \
     $CONNECT_URL;