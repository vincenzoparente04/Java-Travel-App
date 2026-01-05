-- Create table
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER', -- CUSTOMER or PROVIDER


    email VARCHAR(255),
    country VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    provider_username VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DOUBLE PRECISION NOT NULL DEFAULT 10.0
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    user_username VARCHAR(100) NOT NULL,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    booking_date DATE NOT NULL
);


-- Insert data
INSERT INTO users (username, password, role, email, country)
VALUES ('test', '1234',  'CUSTOMER', 'test@sealmail.se', 'Denmark')
ON CONFLICT DO NOTHING;

CREATE TABLE IF NOT EXISTS schedule (
    id SERIAL PRIMARY KEY,
    scheduleTitle VARCHAR(255) NOT NULL,
    scheduleDescription TEXT,
    startTime TIMESTAMP NOT NULL,
    endTime TIMESTAMP NOT NULL,
    userID VARCHAR(255) NOT NULL
);

-- followers management
CREATE TABLE IF NOT EXISTS follows (
    follower_username VARCHAR(255) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    followee_username VARCHAR(255) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (follower_username, followee_username)
);


CREATE TABLE IF NOT EXISTS diary (
    id SERIAL PRIMARY KEY,
    diaryTitle VARCHAR(255) NOT NULL,
    diaryContent TEXT,
    initialDate TIMESTAMP NOT NULL,
    lastModifiedDate TIMESTAMP NOT NULL,
    userID VARCHAR(255) NOT NULL
);
