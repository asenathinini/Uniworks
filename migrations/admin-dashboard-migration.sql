-- Run once against an existing MySQL UniWorks database before deploying this update.
-- Adds account suspension support used by the admin dashboard.
ALTER TABLE users
    ADD COLUMN suspended BOOLEAN NOT NULL DEFAULT FALSE;

-- Step 3 fee-gated flow: status values are longer than the original enum/varchar.
ALTER TABLE job_assignments
    MODIFY COLUMN status VARCHAR(40) NOT NULL;
