-- Create table
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

-- Insert data
INSERT INTO users (username, password)
VALUES ('test', '1234')
ON CONFLICT DO NOTHING;
