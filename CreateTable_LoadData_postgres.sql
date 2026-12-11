-- Connect to the database (psql specific command)
\c MYDB

-- Drop table if it exists to allow for clean re-runs
DROP TABLE IF EXISTS tms_tasks;

-- Create the table
CREATE TABLE tms_tasks (
    id SERIAL PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    status CHAR(1),
    start_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Note: Primary Key automatically creates a unique index on 'id'
-- creating an additional unique index on the same column is redundant in Postgres,
-- but here is the index for 'status' as requested:
CREATE INDEX idx_status ON tms_tasks (status);

-- Insert Data
INSERT INTO tms_tasks (title, description, status, start_date, end_date)
VALUES
    ('Complete Documentation', 'Finalize the project documentation for the upcoming release.', 'P', '2025-01-11 08:00:00', '2025-01-11 10:00:00'),
    ('Review Code', 'Review the code for the new feature implementation and fix any issues.', 'P', '2025-01-11 10:15:00', '2025-01-11 12:15:00'),
    ('Team Meeting', 'Attend the daily stand-up meeting to discuss project progress and blockers.', 'P', '2025-01-11 12:30:00', '2025-01-11 13:00:00'),
    ('Bug Fixes', 'Fix any high-priority bugs reported in the production environment.', 'P', '2025-01-11 13:15:00', '2025-01-11 15:00:00'),
    ('API Integration', 'Integrate third-party API to the existing project and test its functionality.', 'P', '2025-01-11 15:15:00', '2025-01-11 17:00:00'),
    ('Database Cleanup', 'Optimize the database and remove any redundant data entries.', 'P', '2025-01-11 17:15:00', '2025-01-11 19:00:00'),
    ('UI/UX Review', 'Review the UI/UX design of the latest feature with the design team.', 'P', '2025-01-11 19:15:00', '2025-01-11 20:00:00'),
    ('Update Dependencies', 'Update the project dependencies to their latest versions.', 'P', '2025-01-11 20:15:00', '2025-01-11 22:00:00'),
    ('Test Automation', 'Create automated tests for the newly implemented feature.', 'P', '2025-01-11 22:15:00', '2025-01-11 23:59:59.999'),
    ('Server Maintenance', 'Perform maintenance tasks on the server, including backups and updates.', 'P', '2025-01-11 08:00:00', '2025-01-11 09:00:00'),
    ('Client Feedback', 'Review and implement client feedback for the latest product release.', 'P', '2025-01-11 10:00:00', '2025-01-11 11:00:00'),
    ('Deploy to Staging', 'Deploy the latest version of the project to the staging environment.', 'P', '2025-01-11 11:15:00', '2025-01-11 13:00:00'),
    ('Security Audit', 'Perform a security audit of the application and address any vulnerabilities.', 'P', '2025-01-11 13:15:00', '2025-01-11 15:00:00'),
    ('Performance Monitoring', 'Monitor the application performance to identify any bottlenecks or issues.', 'P', '2025-01-11 15:15:00', '2025-01-11 17:00:00'),
    ('Documentation Update', 'Update the internal documentation to reflect the latest changes in the project.', 'P', '2025-01-11 17:15:00', '2025-01-11 19:00:00');


-- ---------------------------------------------------------------
-- Users for JWT login (POST /auth/login)
-- ---------------------------------------------------------------
DROP TABLE IF EXISTS tms_users;

CREATE TABLE tms_users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL, -- BCrypt hash
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
);

-- Local development user only: username "devuser", password "devpass123".
-- Do not load this row into any shared or production database.
INSERT INTO tms_users (username, password, role)
VALUES ('devuser', '$2a$10$yq1xdfaegJWuufGymHOfYOu0XicToAJlhNheIYMhCOGo0lwFJjGPq', 'USER');
