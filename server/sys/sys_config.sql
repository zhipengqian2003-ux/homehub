create table sys.sys_config
(
    variable varchar(128)                        not null,
    value    varchar(128)                        null,
    set_time timestamp default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP,
    set_by   varchar(128)                        null
);

create unique index `PRIMARY`
    on sys.sys_config (variable);

alter table sys.sys_config
    add primary key (variable);

