create table mysql.help_keyword
(
    help_keyword_id int unsigned not null,
    name            char(64)     not null,
    constraint name
        unique (name)
)
    comment 'help keywords' charset = utf8mb3
                            row_format = DYNAMIC
                            stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.help_keyword (help_keyword_id);

alter table mysql.help_keyword
    add primary key (help_keyword_id);

