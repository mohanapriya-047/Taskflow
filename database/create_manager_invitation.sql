-- Change ONLY the email below, then run the whole script (DBeaver: Alt+X).
-- A new random code is generated every time and shown in the result at the bottom.
-- Copy that code: only its hash is stored, so it cannot be shown again.
-- The invitation works once, only for this email, and expires in 7 days.
USE taskflow;
SET @email = 'mohanapriya.1956@gmail.com';   -- <-- put the manager's real email here

SET @code = CONCAT('MGR-', UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16)));

INSERT INTO manager_invitations (email, code_hash, expires_at, used, created_at)
VALUES (LOWER(TRIM(@email)), SHA2(@code, 256), UTC_TIMESTAMP(6) + INTERVAL 7 DAY, FALSE, UTC_TIMESTAMP(6));

SELECT LOWER(TRIM(@email)) AS email, @code AS invitation_code;
