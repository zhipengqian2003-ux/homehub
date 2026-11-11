create table mysql.innodb_index_stats
(
    database_name    varchar(64)                         not null,
    table_name       varchar(199)                        not null,
    index_name       varchar(64)                         not null,
    last_update      timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    stat_name        varchar(64)                         not null,
    stat_value       bigint unsigned                     not null,
    sample_size      bigint unsigned                     null,
    stat_description varchar(1024)                       not null
)
    collate = utf8mb3_bin
    row_format = DYNAMIC
    stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.innodb_index_stats (database_name, table_name, index_name, stat_name);

alter table mysql.innodb_index_stats
    add primary key (database_name, table_name, index_name, stat_name);

