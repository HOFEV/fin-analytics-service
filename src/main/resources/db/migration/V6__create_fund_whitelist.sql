create table fund_whitelist (
                                id bigserial primary key,
                                requested_code varchar(50) not null unique,
                                moex_secid varchar(50),
                                is_active boolean not null default true,
                                display_order integer not null default 0,
                                note text,
                                created_at timestamp not null default now(),
                                updated_at timestamp not null default now()
);