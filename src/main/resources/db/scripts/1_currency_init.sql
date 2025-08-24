--liquibase formatted sql

--changeset krainov:currency_init

create table currency
(
    id         varchar(10) primary key,
    short_name varchar(3)   not null,
    full_name  varchar(100) not null,
    symbol     varchar(3)   not null,
    iso_code   smallint     not null
)