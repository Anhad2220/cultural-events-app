-- Cultural Events Management System - Database Schema
-- PostgreSQL Database: cultural_events_db

-- Drop existing tables (in reverse order of dependencies)
DROP TABLE IF EXISTS audit_log CASCADE;
DROP TABLE IF EXISTS assets CASCADE;
DROP TABLE IF EXISTS registrations CASCADE;
DROP TABLE IF EXISTS events CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Users Table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'ORGANIZER', 'ATTENDEE')),
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED', 'PENDING')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Events Table
CREATE TABLE events (
    event_id SERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(50) NOT NULL CHECK (category IN ('ART_EXHIBITION', 'MUSIC_NIGHT', 'FILM_FESTIVAL', 'THEATRE', 'PHOTOGRAPHY_CONTEST', 'CULTURAL_FAIR', 'DANCE_PERFORMANCE', 'LITERARY_EVENT')),
    venue VARCHAR(200) NOT NULL,
    address TEXT NOT NULL,
    start_datetime TIMESTAMP NOT NULL,
    end_datetime TIMESTAMP NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'CANCELLED', 'COMPLETED')),
    image_path VARCHAR(500),
    organizer_id INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organizer_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT valid_datetime CHECK (end_datetime > start_datetime)
);

-- Registrations Table
CREATE TABLE registrations (
    registration_id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL,
    event_id INTEGER NOT NULL,
    ticket_code VARCHAR(50) UNIQUE NOT NULL,
    status VARCHAR(20) DEFAULT 'CONFIRMED' CHECK (status IN ('CONFIRMED', 'CANCELLED', 'CHECKED_IN')),
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    checked_in_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    UNIQUE(user_id, event_id)
);

-- Assets Table
CREATE TABLE assets (
    asset_id SERIAL PRIMARY KEY,
    event_id INTEGER NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE
);

-- Audit Log Table
CREATE TABLE audit_log (
    log_id SERIAL PRIMARY KEY,
    user_id INTEGER,
    action VARCHAR(50) NOT NULL,
    target_table VARCHAR(50) NOT NULL,
    target_id INTEGER,
    ip_address VARCHAR(50),
    message TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- Create Indexes for Performance
CREATE INDEX idx_events_organizer ON events(organizer_id);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_category ON events(category);
CREATE INDEX idx_events_start_datetime ON events(start_datetime);
CREATE INDEX idx_registrations_user ON registrations(user_id);
CREATE INDEX idx_registrations_event ON registrations(event_id);
CREATE INDEX idx_registrations_status ON registrations(status);
CREATE INDEX idx_audit_log_user ON audit_log(user_id);
CREATE INDEX idx_audit_log_timestamp ON audit_log(timestamp);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- Create Views for Analytics
CREATE VIEW event_stats AS
SELECT 
    e.event_id,
    e.title,
    e.category,
    e.capacity,
    COUNT(r.registration_id) as total_registrations,
    COUNT(CASE WHEN r.status = 'CHECKED_IN' THEN 1 END) as checked_in_count,
    ROUND((COUNT(r.registration_id)::DECIMAL / e.capacity) * 100, 2) as capacity_utilization
FROM events e
LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED'
GROUP BY e.event_id, e.title, e.category, e.capacity;

-- Create View for Organizer Dashboard
CREATE VIEW organizer_dashboard_stats AS
SELECT 
    u.user_id as organizer_id,
    COUNT(DISTINCT e.event_id) as total_events,
    COUNT(DISTINCT r.registration_id) as total_attendees,
    COUNT(DISTINCT CASE WHEN e.status = 'PUBLISHED' THEN e.event_id END) as published_events
FROM users u
LEFT JOIN events e ON u.user_id = e.organizer_id
LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED'
WHERE u.role = 'ORGANIZER'
GROUP BY u.user_id;
