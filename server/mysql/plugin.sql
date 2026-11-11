create table mysql.plugin
(
    name varchar(64)  default '' not null,
    dl   varchar(128) default '' not null
)
    comment 'MySQL plugins' charset = utf8mb3
                            row_format = DYNAMIC
                            stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.plugin (name);

alter table mysql.plugin
    add primary key (name);

