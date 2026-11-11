create table mysql.time_zone_transition_type
(
    Time_zone_id       int unsigned                 not null,
    Transition_type_id int unsigned                 not null,
    Offset             int              default 0   not null,
    Is_DST             tinyint unsigned default '0' not null,
    Abbreviation       char(8)          default ''  not null
)
    comment 'Time zone transition types' charset = utf8mb3
                                         row_format = DYNAMIC
                                         stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.time_zone_transition_type (Time_zone_id, Transition_type_id);

alter table mysql.time_zone_transition_type
    add primary key (Time_zone_id, Transition_type_id);

