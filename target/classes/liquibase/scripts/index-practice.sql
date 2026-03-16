-- changeset Evgeniy:1
CREATE TABLE IF NOT EXISTS notification_task (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    message_text TEXT NOT NULL,
    notification_date_time TIMESTAMP NOT NULL
);

-- changeset Evgeniy:2
CREATE INDEX IF NOT EXISTS idx_notification_task_chat_id ON notification_task(chat_id);

