insert into issuers (name, country, description)
values
    ('Минфин РФ', 'Россия', 'Государственный эмитент'),
    ('ООО Пример Финанс', 'Россия', 'Тестовый корпоративный эмитент');

insert into bonds (
    name, ticker, isin, issuer_id, currency,
    nominal_value, current_price, coupon_type, coupon_percent,
    coupon_frequency_per_year, maturity_date, risk_rating,
    annual_yield_percent, min_investment_amount, description,
    source, external_id, last_market_data_at
)
values
    (
        'ОФЗ 26238',
        'SU26238RMFS4',
        'SU26238RMFS4',
        1,
        'RUB',
        1000.0000,
        940.0000,
        'FIXED',
        7.1000,
        2,
        '2041-05-15',
        'AAA',
        8.3000,
        940.0000,
        'Пример государственной облигации с фиксированным купоном',
        'SEED',
        'bond-seed-1',
        now()
    ),
    (
        'Корпоративная облигация Пример 001Р',
        'RU000A0JX0J2',
        'RU000A0JX0J2',
        2,
        'RUB',
        1000.0000,
        980.0000,
        'FIXED',
        10.5000,
        4,
        '2028-09-01',
        'BBB',
        11.2000,
        980.0000,
        'Пример корпоративной облигации для тестов',
        'SEED',
        'bond-seed-2',
        now()
    );

insert into gold_funds (
    name, ticker, currency, current_price, return_1y_percent,
    min_investment_amount, description, source, external_id, last_market_data_at
)
values
    (
        'Тестовый золотой фонд',
        'GOLDTEST',
        'RUB',
        1520.5000,
        18.4000,
        1520.5000,
        'Тестовый фонд, отражающий динамику золота',
        'SEED',
        'gold-seed-1',
        now()
    );

insert into education_categories (name, slug)
values
    ('Базовые понятия', 'basic'),
    ('Инструменты', 'instruments');

insert into education_articles (title, slug, summary, content, category_id)
values
    (
        'Что такое инфляция',
        'what-is-inflation',
        'Краткое объяснение понятия инфляции.',
        'Инфляция — это устойчивый рост общего уровня цен, из-за которого со временем снижается покупательная способность денег.',
        1
    ),
    (
        'Что такое облигация',
        'what-is-bond',
        'Краткое объяснение сути облигации.',
        'Облигация — это долговой инструмент, по которому эмитент обязуется вернуть номинал и выплачивать купонный доход.',
        2
    );