-- Insert demo user into user-service database
-- This fixes the 403 "Creator does not exist" error

INSERT INTO users (
    id,
    username,
    email,
    name,
    bio,
    profile_picture_url,
    created_at,
    updated_at
) VALUES (
    1,
    'demotest',
    'demotest@example.com',
    'Demo Test User',
    'Demo user for testing',
    NULL,
    NOW(),
    NOW()
) ON CONFLICT (id) DO UPDATE SET
    username = EXCLUDED.username,
    email = EXCLUDED.email,
    name = EXCLUDED.name,
    updated_at = NOW();

-- Verify insertion
SELECT id, username, email, name FROM users WHERE id = 1;

