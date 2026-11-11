create table performance_schema.global_variable_attributes
(
    VARIABLE_NAME varchar(64)   not null,
    ATTR_NAME     varchar(32)   not null,
    ATTR_VALUE    varchar(1024) not null
);

