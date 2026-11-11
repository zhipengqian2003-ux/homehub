create table mysql.help_category
(
    help_category_id   smallint unsigned not null,
    name               char(64)          not null,
    parent_category_id smallint unsigned null,
    url                text              not null,
    constraint name
        unique (name)
)
    comment 'help categories' charset = utf8mb3
                              row_format = DYNAMIC
                              stats_persistent = 0;

create unique index `PRIMARY`
    on mysql.help_category (help_category_id);

alter table mysql.help_category
    add primary key (help_category_id);

