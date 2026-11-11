create table mysql.proxies_priv
(
    Host         char(255) charset ascii default ''                not null,
    User         char(32)                default ''                not null,
    Proxied_host char(255) charset ascii default ''                not null,
    Proxied_user char(32)                default ''                not null,
    With_grant   tinyint(1)              default 0                 not null,
    Grantor      varchar(288)            default ''                not null,
    Timestamp    timestamp               default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
)
    comment 'User proxy privileges' collate = utf8mb3_bin
                                    row_format = DYNAMIC
                                    stats_persistent = 0;

create index Grantor
    on mysql.proxies_priv (Grantor);

create unique index `PRIMARY`
    on mysql.proxies_priv (Host, User, Proxied_host, Proxied_user);

alter table mysql.proxies_priv
    add primary key (Host, User, Proxied_host, Proxied_user);

