create table mysql.replication_group_configuration_version
(
    name    char(255) charset ascii not null comment 'The configuration name.',
    version bigint unsigned         not null comment 'The version of the configuration name.'
)
    comment 'The group configuration version.' row_format = DYNAMIC
                                               stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.replication_group_configuration_version (name);

alter table mysql.replication_group_configuration_version
    add primary key (name);

