-- V2: Create face_enrollments table
CREATE TABLE face_enrollments (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id          BIGINT       NOT NULL,
    zepiris_face_id  VARCHAR(128) NOT NULL,
    tenant           VARCHAR(128) NOT NULL,
    status           VARCHAR(30)  NOT NULL,
    enrolled_at      DATETIME     NOT NULL,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_face_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_face_user UNIQUE (user_id)
);
