-- Hibernate 7 은 @Version 컬럼을 NOT NULL 로 매핑한다. 컬럼을 추가하기 전에 만들어진 행은 version 이 NULL 일 수 있어 먼저 채운다.
UPDATE todo_alarms
SET version = 0
WHERE version IS NULL;

ALTER TABLE todo_alarms
    MODIFY COLUMN version BIGINT NOT NULL;
