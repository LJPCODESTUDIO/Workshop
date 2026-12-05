alter table workshop add start_time datetime null;

update workshop set start_time='2026-12-01 12:00:00' where id=1;
update workshop set start_time='2026-12-01 1:00:00' where id=2;
update workshop set start_time='2026-12-15 8:30:00' where id=3;
update workshop set start_time='2026-12-15 9:50:00' where id=4;
update workshop set start_time='2026-12-17 14:30:00' where id=5;
update workshop set start_time='2026-12-17 13:00:00' where id=6;
update workshop set start_time='2026-12-17 9:00:00' where id=7;
update workshop set start_time='2026-12-19 7:30:00' where id=8;
update workshop set start_time='2026-12-19 13:00:00' where id=9;

alter table workshop modify start_time datetime not null;