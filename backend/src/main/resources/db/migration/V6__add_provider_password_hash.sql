ALTER TABLE providers
    ADD COLUMN password_hash VARCHAR(255);

-- Ako već imaš providere u bazi i ne želiš da puca migrate:
-- privremeno postavi default password za postojeće (nije production, samo dev)
-- UPDATE providers SET password_hash = '$2a$10$REPLACE_WITH_BCRYPT_HASH' WHERE password_hash IS NULL;

ALTER TABLE providers
    ALTER COLUMN password_hash SET NOT NULL;
