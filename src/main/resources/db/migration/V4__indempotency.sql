create table payment_request (
    id  uuid primary key default gen_random_uuid(),
    idempotency_key text not null unique,
    request_snapshot    jsonb not null,
    response_snapshot   jsonb,
    created_at  timestamptz not null default now()
);
