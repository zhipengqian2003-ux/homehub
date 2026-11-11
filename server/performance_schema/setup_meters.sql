create table performance_schema.setup_meters
(
    NAME        varchar(63)        not null,
    FREQUENCY   mediumint unsigned not null,
    ENABLED     enum ('YES', 'NO') not null,
    DESCRIPTION varchar(1023)      null
);

create unique index `PRIMARY`
    on performance_schema.setup_meters (NAME)
    using hash;

alter table performance_schema.setup_meters
    add primary key (NAME) using hash;

