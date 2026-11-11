create table performance_schema.host_cache
(
    IP                                         varchar(64)        not null,
    HOST                                       varchar(255)       null,
    HOST_VALIDATED                             enum ('YES', 'NO') not null,
    SUM_CONNECT_ERRORS                         bigint             not null,
    COUNT_HOST_BLOCKED_ERRORS                  bigint             not null,
    COUNT_NAMEINFO_TRANSIENT_ERRORS            bigint             not null,
    COUNT_NAMEINFO_PERMANENT_ERRORS            bigint             not null,
    COUNT_FORMAT_ERRORS                        bigint             not null,
    COUNT_ADDRINFO_TRANSIENT_ERRORS            bigint             not null,
    COUNT_ADDRINFO_PERMANENT_ERRORS            bigint             not null,
    COUNT_FCRDNS_ERRORS                        bigint             not null,
    COUNT_HOST_ACL_ERRORS                      bigint             not null,
    COUNT_NO_AUTH_PLUGIN_ERRORS                bigint             not null,
    COUNT_AUTH_PLUGIN_ERRORS                   bigint             not null,
    COUNT_HANDSHAKE_ERRORS                     bigint             not null,
    COUNT_PROXY_USER_ERRORS                    bigint             not null,
    COUNT_PROXY_USER_ACL_ERRORS                bigint             not null,
    COUNT_AUTHENTICATION_ERRORS                bigint             not null,
    COUNT_SSL_ERRORS                           bigint             not null,
    COUNT_MAX_USER_CONNECTIONS_ERRORS          bigint             not null,
    COUNT_MAX_USER_CONNECTIONS_PER_HOUR_ERRORS bigint             not null,
    COUNT_DEFAULT_DATABASE_ERRORS              bigint             not null,
    COUNT_INIT_CONNECT_ERRORS                  bigint             not null,
    COUNT_LOCAL_ERRORS                         bigint             not null,
    COUNT_ACCOUNT_LOCKED_ERRORS unknown null,
    COUNT_TEMPORARY_ACCOUNT_LOCKED_ERRORS unknown null,
    COUNT_UNKNOWN_ERRORS                       bigint             not null,
    FIRST_SEEN                                 timestamp          not null,
    LAST_SEEN                                  timestamp          not null,
    FIRST_ERROR_SEEN                           timestamp          null,
    LAST_ERROR_SEEN                            timestamp          null
);

create index HOST
    on performance_schema.host_cache (HOST)
    using hash;

create unique index `PRIMARY`
    on performance_schema.host_cache (IP)
    using hash;

alter table performance_schema.host_cache
    add primary key (IP) using hash;

