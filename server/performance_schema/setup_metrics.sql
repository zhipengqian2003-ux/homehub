create table performance_schema.setup_metrics
(
    NAME        varchar(63)                                                           not null,
    METER       varchar(63)                                                           not null,
    METRIC_TYPE enum ('ASYNC COUNTER', 'ASYNC UPDOWN COUNTER', 'ASYNC GAUGE COUNTER') not null,
    NUM_TYPE    enum ('INTEGER', 'DOUBLE')                                            not null,
    UNIT        varchar(63)                                                           null,
    DESCRIPTION varchar(1023)                                                         null
);

create unique index `PRIMARY`
    on performance_schema.setup_metrics (NAME)
    using hash;

alter table performance_schema.setup_metrics
    add primary key (NAME) using hash;

