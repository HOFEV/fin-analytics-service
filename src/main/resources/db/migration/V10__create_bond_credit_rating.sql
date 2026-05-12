create table bond_credit_rating (
                                    id bigserial primary key,

                                    isin varchar(12) not null,
                                    secid varchar(32),

                                    rating_value_raw varchar(64),
                                    rating_value_normalized varchar(16),

                                    rating_agency varchar(64),
                                    rating_scale varchar(128),
                                    rating_object_type varchar(64),

                                    rating_action varchar(128),
                                    rating_status varchar(64),
                                    is_active boolean not null default true,

                                    rating_date date,

                                    source_name varchar(128) not null,
                                    source_url text,

                                    checked_at timestamp not null default now(),
                                    created_at timestamp not null default now(),
                                    updated_at timestamp not null default now()
);

create unique index ux_bond_credit_rating_isin
    on bond_credit_rating(isin);

create index idx_bond_credit_rating_secid
    on bond_credit_rating(secid);

create index idx_bond_credit_rating_checked_at
    on bond_credit_rating(checked_at);

create index idx_bond_credit_rating_normalized
    on bond_credit_rating(rating_value_normalized);