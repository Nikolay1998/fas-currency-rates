--liquibase formatted sql

--changeset krainov:rate_init

create table rate
(
    id               bigint primary key generated always as IDENTITY,
    from_currency_id varchar(10)  not null,
    to_currency_id   varchar(10)  not null,
    valid_from       date    not null,
    valid_to         date    not null,
    rate             decimal not null,
    foreign key (from_currency_id) REFERENCES currency (id) on update cascade,
    foreign key (to_currency_id) REFERENCES currency (id) on update cascade
)