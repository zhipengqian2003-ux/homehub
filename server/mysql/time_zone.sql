create table mysql.time_zone
(
    Time_zone_id     int unsigned,
    Use_leap_seconds enum ('Y', 'N') default 'N' not null
)
    comment 'Time zones' charset = utf8mb3
                         row_format = DYNAMIC
                         stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.time_zone (Time_zone_id);

alter table mysql.time_zone
    add primary key (Time_zone_id);

alter table mysql.time_zone
    modify Time_zone_id int unsigned auto_increment;

