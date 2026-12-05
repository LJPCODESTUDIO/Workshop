create table app_user (
    id bigint auto_increment primary key,
    full_name varchar(100) not null,
    email varchar(120) not null unique,
    password_hash varchar(100) not null,
    role varchar(20) not null
);