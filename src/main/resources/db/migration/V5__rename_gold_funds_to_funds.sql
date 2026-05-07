alter table gold_funds rename to funds;

alter index idx_gold_funds_current_price rename to idx_funds_current_price;
alter index idx_gold_funds_return_1y_percent rename to idx_funds_return_1y_percent;