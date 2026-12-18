-- 기존 calendar_event 테이블에만 한 번 적용한다.
ALTER TABLE calendar_event
    ADD COLUMN ends_at DATETIME(6) NULL AFTER starts_at;
ALTER TABLE calendar_event
    ADD COLUMN all_day BOOLEAN NOT NULL DEFAULT FALSE AFTER ends_at;
