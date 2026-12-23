--liquibase formatted sql

--changeset servr:1

CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS students_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS teachers_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY,
    fio VARCHAR(255),
    group_of_students VARCHAR(255),
    phone_number VARCHAR(255),
    user_id BIGINT UNIQUE REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS teachers (
    id BIGINT PRIMARY KEY,
    fio VARCHAR(255),
    user_id BIGINT UNIQUE REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS teacher_groups (
    teacher_id BIGINT NOT NULL REFERENCES teachers(id),
    group_name VARCHAR(255)
);
