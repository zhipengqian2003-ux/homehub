create table performance_schema.variables_metadata
(
    VARIABLE_NAME  varchar(64)                                                            not null,
    VARIABLE_SCOPE enum ('GLOBAL', 'SESSION', 'SESSION_ONLY')                             not null,
    DATA_TYPE      enum ('Integer', 'Numeric', 'String', 'Enumeration', 'Boolean', 'Set') not null,
    MIN_VALUE      varchar(64)                                                            null,
    MAX_VALUE      varchar(64)                                                            null,
    DOCUMENTATION  mediumtext                                                             not null
);

