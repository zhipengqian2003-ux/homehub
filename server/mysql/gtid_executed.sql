create table mysql.gtid_executed
(
    source_uuid    char(36) not null comment 'uuid of the source where the transaction was originally executed.',
    interval_start bigint   not null comment 'First number of interval.',
    interval_end   bigint   not null comment 'Last number of interval.',
    gtid_tag       char(32) not null comment 'GTID Tag.'
)
    row_format = DYNAMIC
    stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.gtid_executed (source_uuid, gtid_tag, interval_start);

alter table mysql.gtid_executed
    add primary key (source_uuid, gtid_tag, interval_start);

