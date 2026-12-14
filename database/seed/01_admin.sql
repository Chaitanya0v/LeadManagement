-- Development seed: initial administrator.
-- Password is documented separately; change it after the first login.
SET time_zone = '+00:00';

INSERT INTO users (full_name, email, password_hash, role, is_active)
VALUES (
    'VC Admin',
    'admin@leadmanagement.local',
    '$2y$10$Z51viOuUKnkRsB0RNmYcZecpzk6tk73tUD2KLha/eSF5ljXJnPhSW',
    'ADMIN',
    TRUE
)
ON DUPLICATE KEY UPDATE
    full_name = 'VC Admin',
    password_hash = '$2y$10$Z51viOuUKnkRsB0RNmYcZecpzk6tk73tUD2KLha/eSF5ljXJnPhSW',
    role = 'ADMIN',
    is_active = TRUE;
