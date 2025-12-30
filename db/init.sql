-- Create table
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

-- Insert data
INSERT INTO users (username, password)
VALUES ('test', '1234')
ON CONFLICT DO NOTHING;

CREATE TABLE IF NOT EXISTS schedule (
    id SERIAL PRIMARY KEY,
    scheduleTitle VARCHAR(255) NOT NULL,
    scheduleDescription TEXT,
    startTime TIMESTAMP NOT NULL,
    endTime TIMESTAMP NOT NULL,
    userID VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS diary (
    id SERIAL PRIMARY KEY,
    diaryTitle VARCHAR(255) NOT NULL,
    diaryContent TEXT,
    initialDate TIMESTAMP NOT NULL,
    lastModifiedDate TIMESTAMP NOT NULL,
    userID VARCHAR(255) NOT NULL
);
