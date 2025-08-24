--liquibase formatted sql

--changeset krainov:currency_is_enabled

alter table currency
    add column is_enabled boolean default false