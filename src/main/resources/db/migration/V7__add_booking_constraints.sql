ALTER TABLE booking
ADD CONSTRAINT uk_student_workshop
UNIQUE (student_id, workshop_id);
