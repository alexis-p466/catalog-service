-- Older writers may have inserted rows during the first release's rollout.
UPDATE book SET created_by = COALESCE(created_by, 'unknown'),
                last_modified_by = COALESCE(last_modified_by, 'unknown')
WHERE created_by IS NULL OR last_modified_by IS NULL;
ALTER TABLE book ALTER COLUMN created_by SET NOT NULL,
                 ALTER COLUMN last_modified_by SET NOT NULL;
