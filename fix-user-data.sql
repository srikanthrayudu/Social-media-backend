-- Fix User Data Mismatch Issue
SELECT id, username, email, name FROM users WHERE username LIKE 'user_%';
-- Check if there are other users with the wrong username pattern

SELECT id, username, email, name, updated_at FROM users WHERE id = 4;
-- Verify the update

WHERE id = 4;
    updated_at = NOW()
    name = 'Srikanth 3',
SET username = 'Srikanth3',
UPDATE users
-- Update the username to match auth-service

SELECT id, username, email, name, created_at FROM users WHERE id = 4;
-- Check current data

\c userdb;
-- Connect to user-service database and update the username

-- This script fixes the username mismatch for user ID 4

