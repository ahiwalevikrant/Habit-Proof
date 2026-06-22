-- V3: Create habits table
CREATE TABLE habits (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT       NOT NULL,
    title           VARCHAR(150) NOT NULL,
    description     VARCHAR(500),
    category        VARCHAR(50)  NOT NULL,
    frequency_type  VARCHAR(30)  NOT NULL DEFAULT 'DAILY',
    requires_selfie BOOLEAN      NOT NULL DEFAULT TRUE,
    status          VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    start_date      DATE         NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_habit_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_habits_user_status ON habits (user_id, status);
