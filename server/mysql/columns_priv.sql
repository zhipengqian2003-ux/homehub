create table mysql.columns_priv
(
    Host        char(255) charset ascii                                          default ''                not null,
    Db          char(64)                                                         default ''                not null,
    User        char(32)                                                         default ''                not null,
    Table_name  char(64)                                                         default ''                not null,
    Column_name char(64)                                                         default ''                not null,
    Timestamp   timestamp                                                        default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    Column_priv set ('Select', 'Insert', 'Update', 'References') charset utf8mb3 default ''                not null
)
    comment 'Column privileges' collate = utf8mb3_bin
                                row_format = DYNAMIC
                                stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.columns_priv (Host, User, Db, Table_name, Column_name);

alter table mysql.columns_priv
    add primary key (Host, User, Db, Table_name, Column_name);

