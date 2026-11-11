create table mysql.component
(
    component_id       int unsigned,
    component_group_id int unsigned not null,
    component_urn      text         not null
)
    comment 'Components' charset = utf8mb3
                         row_format = DYNAMIC;

create unique index `PRIMARY`
    on mysql.component (component_id);

alter table mysql.component
    add primary key (component_id);

alter table mysql.component
    modify component_id int unsigned auto_increment;

