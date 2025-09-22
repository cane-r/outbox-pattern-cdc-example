-- Create outbox_event table if not exists
CREATE TABLE IF NOT EXISTS public.outbox_event (
    id UUID PRIMARY KEY,
    aggregateid TEXT NOT NULL,
    aggregatetype TEXT NOT NULL,
    eventtype TEXT NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT now()
);


-- Create publication for Debezium
CREATE PUBLICATION debezium_pub_orders FOR TABLE public.outbox_event;
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

GRANT CONNECT ON DATABASE orders_db TO orderuser;
GRANT USAGE ON SCHEMA public TO orderuser;
GRANT SELECT ON public.outbox_event TO orderuser;
ALTER USER orderuser WITH REPLICATION;