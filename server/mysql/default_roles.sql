create table mysql.default_roles
(
    HOST              char(255) charset ascii default ''  not null,
    USER              char(32)                default ''  not null,
    DEFAULT_ROLE_HOST char(255) charset ascii default '%' not null,
    DEFAULT_ROLE_USER char(32)                default ''  not null
)
    comment 'Default roles' collate = utf8mb3_bin
                            row_format = DYNAMIC
                            stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.default_roles (HOST, USER, DEFAULT_ROLE_HOST, DEFAULT_ROLE_USER);

alter table mysql.default_roles
    add primary key (HOST, USER, DEFAULT_ROLE_HOST, DEFAULT_ROLE_USER);

