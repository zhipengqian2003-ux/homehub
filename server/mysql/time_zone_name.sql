create table mysql.time_zone_name
(
    Name         char(64)     not null,
    Time_zone_id int unsigned not null
)
    comment 'Time zone names' charset = utf8mb3
                              row_format = DYNAMIC
                              stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.time_zone_name (Name);

alter table mysql.time_zone_name
    add primary key (Name);

