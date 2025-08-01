--liquibase formatted sql

--changeset krainov:currency_coingecko_code

alter table currency
    add column coingecko_code varchar(255)