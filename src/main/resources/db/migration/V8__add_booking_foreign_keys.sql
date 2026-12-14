ALTER TABLE booking
ADD CONSTRAINT fk_booking_student
FOREIGN KEY (student_id) REFERENCES app_user(id);

ALTER TABLE booking
ADD CONSTRAINT fk_booking_workshop
FOREIGN KEY (workshop_id) REFERENCES workshop(id);
