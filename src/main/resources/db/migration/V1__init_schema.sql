create table issuers (
                         id bigserial primary key,
                         name varchar(255) not null,
                         country varchar(100),
                         description text,
                         created_at timestamp not null default now(),
                         updated_at timestamp not null default now()
);

create table bonds (
                       id bigserial primary key,
                       name varchar(255) not null,
                       ticker varchar(50) not null unique,
                       isin varchar(50),
                       issuer_id bigint not null references issuers(id),
                       currency varchar(10) not null default 'RUB',
                       nominal_value numeric(19,4) not null,
                       current_price numeric(19,4) not null,
                       coupon_type varchar(30) not null default 'FIXED',
                       coupon_percent numeric(10,4) not null,
                       coupon_frequency_per_year integer not null,
                       maturity_date date not null,
                       risk_rating varchar(20),
                       annual_yield_percent numeric(10,4),
                       min_investment_amount numeric(19,4) not null,
                       description text,
                       source varchar(50) not null,
                       external_id varchar(100),
                       last_market_data_at timestamp,
                       created_at timestamp not null default now(),
                       updated_at timestamp not null default now()
);

create table gold_funds (
                            id bigserial primary key,
                            name varchar(255) not null,
                            ticker varchar(50) not null unique,
                            currency varchar(10) not null default 'RUB',
                            current_price numeric(19,4) not null,
                            return_1y_percent numeric(10,4),
                            min_investment_amount numeric(19,4) not null,
                            description text,
                            source varchar(50) not null,
                            external_id varchar(100),
                            last_market_data_at timestamp,
                            created_at timestamp not null default now(),
                            updated_at timestamp not null default now()
);

create table education_categories (
                                      id bigserial primary key,
                                      name varchar(100) not null,
                                      slug varchar(100) not null unique
);

create table education_articles (
                                    id bigserial primary key,
                                    title varchar(255) not null,
                                    slug varchar(255) not null unique,
                                    summary text,
                                    content text not null,
                                    category_id bigint references education_categories(id),
                                    created_at timestamp not null default now(),
                                    updated_at timestamp not null default now()
);

create table market_data_refresh_log (
                                         id bigserial primary key,
                                         asset_type varchar(30) not null,
                                         source varchar(50) not null,
                                         status varchar(30) not null,
                                         started_at timestamp not null,
                                         finished_at timestamp,
                                         updated_items_count integer,
                                         message text
);

create index idx_bonds_current_price on bonds(current_price);
create index idx_bonds_annual_yield_percent on bonds(annual_yield_percent);
create index idx_bonds_risk_rating on bonds(risk_rating);
create index idx_gold_funds_current_price on gold_funds(current_price);
create index idx_gold_funds_return_1y_percent on gold_funds(return_1y_percent);
create index idx_education_articles_slug on education_articles(slug);