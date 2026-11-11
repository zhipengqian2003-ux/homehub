create table mysql.help_relation
(
    help_topic_id   int unsigned not null,
    help_keyword_id int unsigned not null
)
    comment 'keyword-topic relation' charset = utf8mb3
                                     row_format = DYNAMIC
                                     stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.help_relation (help_keyword_id, help_topic_id);

alter table mysql.help_relation
    add primary key (help_keyword_id, help_topic_id);

