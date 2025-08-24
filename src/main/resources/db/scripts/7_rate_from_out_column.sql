--liquibase formatted sql

--changeset krainov:rate_from_out_column

alter table rate
    add column currency_pair varchar(21) GENERATED ALWAYS AS (from_currency_id || '_' || to_currency_id) STORED;

create index idx_rate_currency_pair ON rate (currency_pair);