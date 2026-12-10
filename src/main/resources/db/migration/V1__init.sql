-- Справочник счетов. Баланс здесь НЕ хранится: он выводится из журнала
-- ledger_entry (single source of truth — только сами проводки).
create table account (
    id         uuid primary key,
    currency   varchar(3)  not null check (currency ~ '^[A-Z]{3}$'),
    title      text        not null,
    created_at timestamptz not null default now()
);

-- Журнал проводок: append-only. Ошибку исправляют контр-проводкой,
-- а не UPDATE/DELETE. Нулевая сумма запрещена: проводки, которая ничего
-- не меняет, существовать не должно.
create table ledger_entry (
    id          bigint generated always as identity primary key,
    account_id  uuid        not null references account (id),
    amount      bigint      not null check (amount <> 0),
    txn_id      text        not null,
    description text        not null,
    created_at  timestamptz not null default now()
);

-- Баланс читают как сумму по счёту в порядке возрастания id.
create index ledger_entry__account_idx on ledger_entry (account_id, id);
