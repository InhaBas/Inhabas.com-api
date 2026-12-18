CREATE TABLE calendar_event (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    starts_at DATETIME(6) NOT NULL,
    ends_at DATETIME(6) NULL,
    all_day BOOLEAN NOT NULL DEFAULT FALSE,
    location VARCHAR(255),
    category ENUM('STUDY', 'PYTHON_LECTURE', 'ACADEMIC', 'SOCIAL', 'ALPHA_BETA_TESTER', 'OTHER') NOT NULL,
    description VARCHAR(4000),
    INDEX idx_calendar_event_starts_at (starts_at, id)
) DEFAULT CHARSET=utf8mb4;
