update fund_whitelist
set moex_secid = 'SBRB',
    note = 'Resolved automatically via MOEX debug',
    updated_at = now()
where requested_code = 'SBRB';

update fund_whitelist
set moex_secid = 'TBRU',
    note = 'Resolved automatically via MOEX debug',
    updated_at = now()
where requested_code = 'TBRU@';

update fund_whitelist
set moex_secid = 'TGLD',
    note = 'Resolved automatically via MOEX debug',
    updated_at = now()
where requested_code = 'TGLD@';

update fund_whitelist
set moex_secid = 'OBLG',
    note = 'Resolved automatically via MOEX debug',
    updated_at = now()
where requested_code = 'OBLG';

update fund_whitelist
set note = 'Automatic resolution failed; requires manual investigation',
    updated_at = now()
where requested_code = 'LQDTTMON@';