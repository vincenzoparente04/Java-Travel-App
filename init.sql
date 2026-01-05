CREATE TABLE IF NOT EXISTS users (
    username TEXT PRIMARY KEY,
    password TEXT NOT NULL,
    role TEXT NOT NULL
);

INSERT INTO users (username, password, role)
VALUES ('test', '1234', 'CUSTOMER')
ON CONFLICT DO NOTHING;
