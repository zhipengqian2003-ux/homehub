create table mysql.server_cost
(
    cost_name     varchar(64)                         not null,
    cost_value    float                               null,
    last_update   timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    comment       varchar(1024)                       null,
    default_value float as ((case `cost_name`
                                 when _utf8mb4'disk_temptable_create_cost' then 20.0
                                 when _utf8mb4'disk_temptable_row_cost' then 0.5
                                 when _utf8mb4'key_compare_cost' then 0.05
                                 when _utf8mb4'memory_temptable_create_cost' then 1.0
                                 when _utf8mb4'memory_temptable_row_cost' then 0.1
                                 when _utf8mb4'row_evaluate_cost' then 0.1
                                 else NULL end))
)
    charset = utf8mb3
    row_format = DYNAMIC
    stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.server_cost (cost_name);

alter table mysql.server_cost
    add primary key (cost_name);

