--liquibase formatted sql

--changeset krainov:currency_is_crypto

alter table currency
    add column is_crypto boolean