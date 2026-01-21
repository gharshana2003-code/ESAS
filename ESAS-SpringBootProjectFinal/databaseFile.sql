SELECT * FROM exam_seating.seating;
DELETE FROM seating
WHERE id NOT IN (
    SELECT id FROM (
        SELECT MIN(id) AS id
        FROM seating
        GROUP BY student_id, exam_id, subject_id, block_id, seat_row, seat_column
    ) AS temp
);
CREATE TABLE seating_backup AS SELECT * FROM seating;
DELETE s1 FROM seating s1
INNER JOIN seating s2 
  ON s1.student_id = s2.student_id
  AND s1.exam_id = s2.exam_id
  AND s1.subject_id = s2.subject_id
  AND s1.block_id = s2.block_id
  AND s1.id > s2.id;

DELETE FROM seating;

/* rejects any insert or update  duplicates */
ALTER TABLE seating
ADD CONSTRAINT unique_seating UNIQUE (student_id, exam_id, subject_id, block_id, seat_row, seat_column);






