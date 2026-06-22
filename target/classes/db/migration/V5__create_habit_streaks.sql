-- V5: Create habit_streaks table
CREATE TABLE habit_streaks (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    habit_id           BIGINT NOT NULL UNIQUE,
    user_id            BIGINT NOT NULL,
    current_streak     INT    NOT NULL DEFAULT 0,
    longest_streak     INT    NOT NULL DEFAULT 0,
    last_check_in_date DATE,
    updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_streak_habit FOREIGN KEY (habit_id) REFERENCES habits (id),
    CONSTRAINT fk_streak_user  FOREIGN KEY (user_id)  REFERENCES users (id)
);
