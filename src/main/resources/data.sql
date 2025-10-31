-- Админ
INSERT INTO app_user (email, password_hash, name)
SELECT 'admin@local', '$2a$10$0fN0G2qzV2Z9tq0mG6y8Ne4s7xqCwR2mB9P3mZc0E8n9pM9dX2xze', 'Admin'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email='admin@local');

INSERT INTO app_user_roles(app_user_id, roles)
SELECT id, 'ADMIN' FROM app_user WHERE email='admin@local'
AND NOT EXISTS (SELECT 1 FROM app_user_roles WHERE app_user_id=(SELECT id FROM app_user WHERE email='admin@local') AND roles='ADMIN');

-- Менеджер
INSERT INTO app_user (email, password_hash, name)
SELECT 'manager@local', '$2a$10$0fN0G2qzV2Z9tq0mG6y8Ne4s7xqCwR2mB9P3mZc0E8n9pM9dX2xze', 'Manager'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email='manager@local');

INSERT INTO app_user_roles(app_user_id, roles)
SELECT id, 'MANAGER' FROM app_user WHERE email='manager@local'
AND NOT EXISTS (SELECT 1 FROM app_user_roles WHERE app_user_id=(SELECT id FROM app_user WHERE email='manager@local') AND roles='MANAGER');

-- Пользователь
INSERT INTO app_user (email, password_hash, name)
SELECT 'user@local', '$2a$10$0fN0G2qzV2Z9tq0mG6y8Ne4s7xqCwR2mB9P3mZc0E8n9pM9dX2xze', 'User'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email='user@local');

INSERT INTO app_user_roles(app_user_id, roles)
SELECT id, 'USER' FROM app_user WHERE email='user@local'
AND NOT EXISTS (SELECT 1 FROM app_user_roles WHERE app_user_id=(SELECT id FROM app_user WHERE email='user@local') AND roles='USER');
