UPDATE book SET created_by = COALESCE(created_by, 'unknown'), last_modified_by = COALESCE(last_modified_by, 'unknown') WHERE created_by IS NULL OR last_modified_by IS NULL;
