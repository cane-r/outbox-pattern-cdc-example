#!/bin/bash
set -e

CONNECT_URL="http://connect:8083/connectors";

echo "Registering payment-outbox-connector..."
curl -X POST -H "Content-Type: application/json" \
     --data @/connectors/payments/payment-outbox-connector.json \
     $CONNECT_URL;