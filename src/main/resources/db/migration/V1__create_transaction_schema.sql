create table accounts (
    id uuid primary key,
    holder_name varchar(120) not null,
    balance numeric(19, 2) not null,
    currency_code varchar(3) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table cards (
    id uuid primary key,
    account_id uuid not null references accounts(id),
    card_number_mask varchar(25) not null,
    holder_name varchar(120) not null,
    brand varchar(30) not null,
    status varchar(20) not null,
    credit_limit numeric(19, 2) not null,
    available_limit numeric(19, 2) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table transactions (
    id uuid primary key,
    card_id uuid not null references cards(id),
    account_id uuid not null references accounts(id),
    reference varchar(60) not null,
    merchant_name varchar(120) not null,
    amount numeric(19, 2) not null,
    transaction_type varchar(20) not null,
    transaction_status varchar(20) not null,
    failure_reason varchar(255),
    created_at timestamp with time zone not null
);

create index idx_transactions_card_created_at on transactions(card_id, created_at desc);
create index idx_transactions_created_at on transactions(created_at desc);
create index idx_transactions_reference on transactions(reference);

