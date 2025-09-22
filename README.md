# Outbox pattern example with change data capture (CDC)
- Debezium(kafka connect) + Kafka (KRaft) + Kafka UI + Spring Boot + Postgres
- nginx loadbalancer for balancing requests to order service
- Debezium detect changes done to both orders and payments databases through wal logs , and sends messages to kafka
- order-service (writes orders + outbox table + consumes payment events)
- payment-service (writes payments + outbox table + consumes order events)
- Auto-register Debezium connector from infrastructure/connectors
- Event ordering across consumers is through aggregate which is the order_id
- Unit tests of both services
- Integration tests with TestContainers

Run:
1. ```docker-compose  up --build``` ( if you want to spin off multiple services , run ```docker-compose up --build --scale order-service=3 --scale payment-service=3```
)
2. Wait for services to start
3. Create an order: POST "http://localhost:9090/api/orders/" , like

```
for i in {1..30}; do curl -X POST "http://127.0.0.1:9090/api/orders/" -H "Content-Type: application/json" -d '{ "productId": 123, "userId":3}'; done;
```

or if you have wrk load generator tool installed on your machine(12 threads , 100 concurrent connections , 30 seconds , hitting api gateway)
```
wrk -s wrk_post.lua -t12 -c100 -d30s http://127.0.0.1:9090/
```
