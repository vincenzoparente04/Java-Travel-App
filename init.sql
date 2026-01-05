CREATE TABLE IF NOT EXISTS users (
    username TEXT PRIMARY KEY,
    password TEXT NOT NULL,
    role TEXT NOT NULL,
    email TEXT NOT NULL,
    country TEXT NOT NULL
);

INSERT INTO users (username, password, role, email, country)
VALUES ('test', '1234', 'CUSTOMER', "test@sealmail.se", "Denmark")
ON CONFLICT DO NOTHING;
