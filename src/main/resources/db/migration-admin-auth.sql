SET NAMES utf8mb4;

ALTER TABLE user ADD COLUMN username VARCHAR(64) NULL AFTER nickname;
ALTER TABLE user ADD COLUMN password_hash VARCHAR(64) NULL AFTER email;

UPDATE user
SET username = 'admin',
    password_hash = 'a9309a3ee5a951b5761fb7ee96a76a69f8321ced52cdaba6c486dc0cbc922359',
    updated_at = UNIX_TIMESTAMP() * 1000
WHERE user_type = 1
  AND (username IS NULL OR username = '');
