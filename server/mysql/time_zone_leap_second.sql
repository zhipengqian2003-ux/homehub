create table mysql.time_zone_leap_second
(
    Transition_time bigint not null,
    Correction      int    not null
)
    comment 'Leap seconds information for time zones' charset = utf8mb3
                                                      row_format = DYNAMIC
                                                      stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.time_zone_leap_second (Transition_time);

alter table mysql.time_zone_leap_second
    add primary key (Transition_time);

