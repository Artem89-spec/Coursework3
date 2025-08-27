-- liquibase formatted sql

-- changeset azhuravlev:1
create table notification_task (
id SERIAL PRIMARY KEY,
chat_id BIGINT NOT NULL,
message TEXT NOT NULL,
send_time TIMESTAMP NOT NULL
)

-- rollback DROP TABLE notification_task;