-- Seed default admin user
MERGE INTO users u
USING (SELECT 'arhamad@qou.edu' AS email FROM dual) s
ON (u.email = s.email)
WHEN NOT MATCHED THEN INSERT (id, email, password, first_name, last_name, role, created_by, updated_by)
VALUES (users_seq.NEXTVAL, 'arhamad@qou.edu',
        '$2a$10$kuL8bM6wsyjZTCZu5pD02u0ZfKkBOJ3q6XJpBqpzItiZQIvleXBPy', -- qou_123
        'Admin', 'User', 'ADMIN', 'SYSTEM', 'SYSTEM');