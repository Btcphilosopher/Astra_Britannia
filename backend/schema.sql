-- ==========================================
-- Astra Britannia Database Schema (PostgreSQL)
-- ==========================================

-- 1. Users & Authentications
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    mfa_secret VARCHAR(100),
    biometric_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Spacecraft Registry & Rockets
CREATE TABLE rockets (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    payload_capacity_kg INTEGER NOT NULL,
    engines_spec VARCHAR(255) NOT NULL,
    mfg_location VARCHAR(100) NOT NULL,
    specifications TEXT,
    operational_status VARCHAR(50) DEFAULT 'ACTIVE'
);

-- 3. Spacecraft Fleet & Satellites
CREATE TABLE satellites (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    payload_type VARCHAR(100) NOT NULL,
    resolution_spec VARCHAR(50),
    orbit_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) DEFAULT 'ORBITING',
    last_contact TIMESTAMP
);

-- 4. Payloads & Transport Contracts
CREATE TABLE payloads (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    weight_kg INTEGER NOT NULL,
    owner_company VARCHAR(100) NOT NULL,
    contract_value NUMERIC(15,2),
    status VARCHAR(50) DEFAULT 'DOCKED'
);

-- 5. Missions & Launches
CREATE TABLE missions (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    rocket_id INTEGER REFERENCES rockets(id),
    payload_id INTEGER REFERENCES payloads(id),
    destination VARCHAR(100) NOT NULL,
    launch_window VARCHAR(100) NOT NULL,
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    countdown_seconds BIGINT,
    trajectory_mapping TEXT
);

-- 6. Real-Time Telemetry Stream
CREATE TABLE telemetry (
    id BIGSERIAL PRIMARY KEY,
    mission_id VARCHAR(50) REFERENCES missions(id),
    speed_kmh NUMERIC(8,2) NOT NULL,
    altitude_km NUMERIC(8,2) NOT NULL,
    core_health NUMERIC(5,2) NOT NULL,
    elapsed_seconds INTEGER NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. Commercial Bookings & Tour Tickets
CREATE TABLE factory_tours (
    id SERIAL PRIMARY KEY,
    visitor_name VARCHAR(100) NOT NULL,
    visitor_email VARCHAR(100) NOT NULL,
    tour_date VARCHAR(50) NOT NULL,
    guest_count INTEGER NOT NULL,
    tour_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 8. Careers Application Entries
CREATE TABLE career_applications (
    id SERIAL PRIMARY KEY,
    applicant_name VARCHAR(100) NOT NULL,
    applicant_email VARCHAR(100) NOT NULL,
    position_title VARCHAR(150) NOT NULL,
    cover_letter TEXT,
    application_status VARCHAR(50) DEFAULT 'UNDER REVIEW',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 9. Commercial Launch Quotes
CREATE TABLE quote_requests (
    id SERIAL PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    contact_name VARCHAR(100) NOT NULL,
    contact_email VARCHAR(100) NOT NULL,
    payload_weight_kg INTEGER NOT NULL,
    orbit_type VARCHAR(50) NOT NULL,
    spec_details TEXT,
    price_estimate VARCHAR(100),
    status VARCHAR(50) DEFAULT 'PENDING REVIEW',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 10. Financial Reporting & Dividend Registry
CREATE TABLE dividend_history (
    id SERIAL PRIMARY KEY,
    ticker_symbol VARCHAR(10) DEFAULT 'ASTB',
    fiscal_year VARCHAR(10) NOT NULL,
    dividend_value NUMERIC(6,2) NOT NULL,
    esg_rating VARCHAR(10) NOT NULL,
    payout_date DATE
);
