create table mysql.help_topic
(
    help_topic_id    int unsigned      not null,
    name             char(64)          not null,
    help_category_id smallint unsigned not null,
    description      text              not null,
    example          text              not null,
    url              text              not null,
    constraint name
        unique (name)
)
    comment 'help topics' charset = utf8mb3
                          row_format = DYNAMIC
                          stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.help_topic (help_topic_id);

alter table mysql.help_topic
    add primary key (help_topic_id);

