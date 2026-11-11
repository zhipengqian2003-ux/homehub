create table mysql.engine_cost
(
    engine_name   varchar(64)                         not null,
    device_type   int                                 not null,
    cost_name     varchar(64)                         not null,
    cost_value    float                               null,
    last_update   timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    comment       varchar(1024)                       null,
    default_value float as ((case `cost_name`
                                 when _utf8mb4'io_block_read_cost' then 1.0
                                 when _utf8mb4'memory_block_read_cost' then 0.25
                                 else NULL end))
)
    charset = utf8mb3
    row_format = DYNAMIC
    stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.engine_cost (cost_name, engine_name, device_type);

alter table mysql.engine_cost
    add primary key (cost_name, engine_name, device_type);

