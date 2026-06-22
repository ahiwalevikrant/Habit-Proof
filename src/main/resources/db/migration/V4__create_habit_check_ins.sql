-- V4: Create habit_check_ins table
CREATE TABLE habit_check_ins (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    habit_id            BIGINT        NOT NULL,
    user_id             BIGINT        NOT NULL,
    image_url           VARCHAR(1000),
    object_key          VARCHAR(600),
    note                VARCHAR(500),
    check_in_date       DATE          NOT NULL,
    verification_status VARCHAR(50)   NOT NULL,
    face_match_score    DECIMAL(6, 4),
    quality_status      VARCHAR(50),
    created_at          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_checkin_habit FOREIGN KEY (habit_id) REFERENCES habits (id),
    CONSTRAINT fk_checkin_user  FOREIGN KEY (user_id)  REFERENCES users (id),
    CONSTRAINT uk_verified_checkin UNIQUE (habit_id, user_id, check_in_date)
);

CREATE INDEX idx_checkins_user_date  ON habit_check_ins (user_id, check_in_date);
CREATE INDEX idx_checkins_habit_date ON habit_check_ins (habit_id, check_in_date);
