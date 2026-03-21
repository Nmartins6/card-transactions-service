insert into accounts (id, holder_name, balance, currency_code, created_at, updated_at)
values
    ('11111111-1111-1111-1111-111111111111', 'Ana Silva', 2500.00, 'BRL', current_timestamp, current_timestamp),
    ('22222222-2222-2222-2222-222222222222', 'Bruno Costa', 80.00, 'BRL', current_timestamp, current_timestamp);

insert into cards (id, account_id, card_number_mask, holder_name, brand, status, credit_limit, available_limit, created_at, updated_at)
values
    ('aaaaaaaa-1111-1111-1111-111111111111', '11111111-1111-1111-1111-111111111111', '4111 **** **** 1024', 'Ana Silva', 'VISA', 'ACTIVE', 3000.00, 3000.00, current_timestamp, current_timestamp),
    ('bbbbbbbb-2222-2222-2222-222222222222', '22222222-2222-2222-2222-222222222222', '5555 **** **** 2048', 'Bruno Costa', 'MASTERCARD', 'INACTIVE', 1500.00, 1500.00, current_timestamp, current_timestamp),
    ('cccccccc-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', '5067 **** **** 3096', 'Bruno Costa', 'ELO', 'ACTIVE', 100.00, 100.00, current_timestamp, current_timestamp);

