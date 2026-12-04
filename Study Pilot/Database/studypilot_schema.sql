-- StudyPilot database schema
CREATE DATABASE IF NOT EXISTS studypilot_db;
USE studypilot_db;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tasks (
    task_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    category ENUM('Assignment','Quiz','Exam','Project','Presentation','Other') NOT NULL DEFAULT 'Other',
    deadline DATETIME NOT NULL,
    priority ENUM('High','Medium','Low') NOT NULL DEFAULT 'Medium',
    estimated_hours DECIMAL(5,2) NOT NULL,
    status ENUM('Pending','In Progress','Completed') NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_estimated_hours CHECK (estimated_hours > 0),
    CONSTRAINT fk_task_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS study_plans (
    plan_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    plan_date DATE NOT NULL,
    available_hours DECIMAL(5,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_available_hours CHECK (available_hours > 0),
    CONSTRAINT fk_plan_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS study_plan_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    task_id INT NOT NULL,
    allocated_hours DECIMAL(5,2) NOT NULL,
    sequence_no INT NOT NULL,
    CONSTRAINT chk_allocated_hours CHECK (allocated_hours > 0),
    CONSTRAINT chk_sequence_no CHECK (sequence_no > 0),
    CONSTRAINT uq_plan_sequence UNIQUE (plan_id, sequence_no),
    CONSTRAINT fk_item_plan FOREIGN KEY (plan_id) REFERENCES study_plans(plan_id) ON DELETE CASCADE,
    CONSTRAINT fk_item_task FOREIGN KEY (task_id) REFERENCES tasks(task_id) ON DELETE CASCADE
);

CREATE INDEX idx_task_user_status ON tasks(user_id, status);
CREATE INDEX idx_task_deadline ON tasks(deadline);
CREATE INDEX idx_plan_user_date ON study_plans(user_id, plan_date);

SHOW TABLES;
DESCRIBE users;
DESCRIBE tasks;
DESCRIBE study_plans;
DESCRIBE study_plan_items;
