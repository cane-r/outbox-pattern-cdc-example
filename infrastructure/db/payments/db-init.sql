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
CREATE PUBLICATION debezium_pub_payments FOR TABLE public.outbox_event;
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

GRANT CONNECT ON DATABASE payments_db TO paymentuser;
GRANT USAGE ON SCHEMA public TO paymentuser;
GRANT SELECT ON public.outbox_event TO paymentuser;
ALTER USER paymentuser WITH REPLICATION;