create table booking (
    id bigint auto_increment primary key,
    student_id bigint not null references app_user(id),
    workshop_id bigint not null references workshop(id),
    booked_at datetime not null
);