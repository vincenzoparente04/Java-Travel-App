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
VALUES ('test', '1234',  'CUSTOMER', 'test@sealmail.se', 'Denmark'),
       ('Alice', '1234', 'PROVIDER', 'alice@sealmail.es', 'Spain'),
       ('Bob', '1234', 'CUSTOMER', 'bob@sealmail.it', 'Italy')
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

--Create conversations
CREATE TABLE IF NOT EXISTS conversations (
    conversationId INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user1Id VARCHAR(255) NOT NULL,
    user2Id VARCHAR(255) NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_conversation_user1
       FOREIGN KEY (user1Id) REFERENCES users(username),

    CONSTRAINT fk_conversation_user2
       FOREIGN KEY (user2Id) REFERENCES users(username),

    CONSTRAINT chk_users_not_same
       CHECK (user1Id <> user2Id)
);

--Insert conversation
INSERT INTO conversations (user1Id, user2Id, createdAt)
VALUES ('test', 'Bob', '2025-01-01 12:00:00'),
       ('test', 'Alice', '2025-01-01 12:00:00');

--Create messages
CREATE TABLE IF NOT EXISTS messages (
    messageId INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conversationId INT NOT NULL,
    senderId VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_message_conversation
        FOREIGN KEY (conversationId) REFERENCES conversations(conversationId)
        ON DELETE CASCADE,

    CONSTRAINT fk_message_sender
        FOREIGN KEY (senderId) REFERENCES users(username)
);

--Insert messages
INSERT INTO messages (conversationId, senderId, content, createdAt)
VALUES (1, 'Bob', 'Hello! This is Bob.', '2025-01-01 12:00:00'),
       (1, 'test', 'Hi~ Nice to meet you.', '2025-01-01 12:10:00'),
       (1, 'Bob', 'How do you do?', '2025-01-01 12:30:00');

-- Travel expenses (one row per expense, monthly budget per user)
CREATE TABLE IF NOT EXISTS expenses (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(30) NOT NULL, -- TRANSPORT, LODGING, FOOD, ACTIVITIES, SHOPPING, OTHER
    amount NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
    expense_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS budgets (
    username VARCHAR(255) PRIMARY KEY REFERENCES users(username) ON DELETE CASCADE,
    monthly_limit NUMERIC(10,2) NOT NULL CHECK (monthly_limit >= 0)
);

-- Social feed: text posts with likes, feed = own posts + posts of followed users
CREATE TABLE IF NOT EXISTS posts (
    id BIGSERIAL PRIMARY KEY,
    author VARCHAR(255) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS post_likes (
    post_id BIGINT NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    username VARCHAR(255) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    PRIMARY KEY (post_id, username)
);
