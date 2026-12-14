-- Development seed: sales team.
-- Shared development password: Sales@123
-- This file is idempotent and safe to run repeatedly.
SET time_zone = '+00:00';

INSERT INTO users (full_name, email, password_hash, role, is_active)
VALUES
    (
        'Ananya Rao',
        'ananya.rao@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'MANAGER',
        TRUE
    ),
    (
        'Kabir Shah',
        'kabir.shah@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'SALES_REP',
        TRUE
    ),
    (
        'Meera Krishnan',
        'meera.krishnan@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'SALES_REP',
        TRUE
    ),
    (
        'Rohan Patel',
        'rohan.patel@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'SALES_REP',
        TRUE
    ),
    (
        'Isha Verma',
        'isha.verma@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'SALES_REP',
        TRUE
    ),
    (
        'Dev Malhotra',
        'dev.malhotra@leadmanagement.local',
        '$2y$10$hKCCTHmSSTugzgotCl8vZO07rNup1lvIY2NafSlsRPlEqzRwQu.Wi',
        'SALES_REP',
        TRUE
    )
ON DUPLICATE KEY UPDATE
    full_name = VALUES(full_name),
    password_hash = VALUES(password_hash),
    role = VALUES(role),
    is_active = TRUE;
