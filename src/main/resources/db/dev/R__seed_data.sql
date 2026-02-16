-- Seed Users (password = "password" bcrypt-encoded)
MERGE INTO users u
USING (SELECT 'admin@example.com' AS email FROM dual) s
ON (u.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, email, password, first_name, last_name, role, created_by, updated_by)
VALUES (users_seq.NEXTVAL, 'admin@example.com',
        '$2a$10$86/myvKmGVfmCfGgHST85OoGkS4e4KMvhHHwzPRQRMs4uUXQot3KG',
        'Admin', 'User', 'ADMIN', 'SYSTEM', 'SYSTEM');

MERGE INTO users u
USING (SELECT 'user@example.com' AS email FROM dual) s
ON (u.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, email, password, first_name, last_name, role, created_by, updated_by)
VALUES (users_seq.NEXTVAL, 'user@example.com',
        '$2a$10$86/myvKmGVfmCfGgHST85OoGkS4e4KMvhHHwzPRQRMs4uUXQot3KG',
        'Regular', 'User', 'USER', 'SYSTEM', 'SYSTEM');

-- Seed Contacts
MERGE INTO contacts c
USING (SELECT 'alice.johnson@example.com' AS email FROM dual) s
ON (c.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, first_name, last_name, email, phone, notes, created_by, updated_by)
VALUES (contacts_seq.NEXTVAL, 'Alice', 'Johnson',
        'alice.johnson@example.com', '+1-555-0101', 'Marketing department lead',
        'SYSTEM', 'SYSTEM');

MERGE INTO contacts c
USING (SELECT 'bob.smith@example.com' AS email FROM dual) s
ON (c.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, first_name, last_name, email, phone, notes, created_by, updated_by)
VALUES (contacts_seq.NEXTVAL, 'Bob', 'Smith',
        'bob.smith@example.com', '+1-555-0102', 'Engineering team member',
        'SYSTEM', 'SYSTEM');

MERGE INTO contacts c
USING (SELECT 'carol.williams@example.com' AS email FROM dual) s
ON (c.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, first_name, last_name, email, phone, notes, created_by, updated_by)
VALUES (contacts_seq.NEXTVAL, 'Carol', 'Williams',
        'carol.williams@example.com', '+1-555-0103', 'Product manager',
        'SYSTEM', 'SYSTEM');
