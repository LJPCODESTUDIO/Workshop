insert into app_user(full_name, email, password_hash, role)
    values ('John Admin', 'john@admin.com', '$2a$10$2OqqKyaniRBYnNVORd.txu5rZi1HBK7bF3ACpzeQ.zFscBOurZ9Zu', 'ADMIN'),
       ('Joe Schmoe', 'joe@schmoe.com', '$2a$10$3mu0RY2MlxNcOE7zWur8yOh5ljLnH.u84r6lkPtW8p2rslWdslNGW', 'STUDENT'),
       ('Sally May', 'sally@may.com', '$2a$10$le.PvjJFJIwT/bpy2M.Qc.0hAobtHc4iBWC81NtHIJa5S1.tK/4ia', 'STUDENT');

insert into booking(student_id, workshop_id, booked_at)
values (2, 1, '2026-11-20 09:23:33'),
       (2, 4, '2026-12-05 10:11:02'),
       (3, 4, '2026-12-05 11:30:02'),
       (2, 6, '2026-12-10 12:30:22'),
       (3, 6, '2026-12-11 12:31:22');
