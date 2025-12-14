CREATE TABLE IF NOT EXISTS users (
    username TEXT PRIMARY KEY,
    password TEXT NOT NULL
);

INSERT INTO users (username, password)
VALUES ('test', '1234')
ON CONFLICT DO NOTHING;
