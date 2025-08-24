--liquibase formatted sql

--changeset krainov:currency_short_name_length

alter table currency
    alter column short_name TYPE varchar(10)