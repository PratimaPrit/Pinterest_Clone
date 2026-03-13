-- Pinterest Backend Database Schema
-- Business Service Database: pinterest_business

DROP DATABASE IF EXISTS pinterest_business;
CREATE DATABASE pinterest_business;
USE pinterest_business;

-- Business profiles table
CREATE TABLE IF NOT EXISTS business_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    business_name VARCHAR(255) NOT NULL,
    business_type VARCHAR(100),
    description TEXT,
    website_url VARCHAR(500),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(50),
    logo_url VARCHAR(500),
    cover_image_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    total_views BIGINT DEFAULT 0,
    total_clicks BIGINT DEFAULT 0,
    total_impressions BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Showcase boards table
CREATE TABLE IF NOT EXISTS showcase_boards (
    profile_id BIGINT NOT NULL,
    board_id BIGINT NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES business_profiles(id) ON DELETE CASCADE,
    PRIMARY KEY (profile_id, board_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Campaigns table
CREATE TABLE IF NOT EXISTS campaigns (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_profile_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    status ENUM('DRAFT', 'PENDING_REVIEW', 'ACTIVE', 'PAUSED', 'COMPLETED', 'REJECTED') DEFAULT 'DRAFT',
    objective ENUM('BRAND_AWARENESS', 'TRAFFIC', 'CONVERSIONS', 'CATALOG_SALES', 'VIDEO_VIEWS'),
    budget DECIMAL(10, 2),
    daily_budget DECIMAL(10, 2),
    spent_amount DECIMAL(10, 2) DEFAULT 0.00,
    start_date TIMESTAMP NULL,
    end_date TIMESTAMP NULL,
    target_audience VARCHAR(500),
    cta_text VARCHAR(100),
    total_impressions BIGINT DEFAULT 0,
    total_clicks BIGINT DEFAULT 0,
    total_saves BIGINT DEFAULT 0,
    total_conversions BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (business_profile_id) REFERENCES business_profiles(id) ON DELETE CASCADE,
    INDEX idx_business_profile (business_profile_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Sponsored pins table
CREATE TABLE IF NOT EXISTS sponsored_pins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    campaign_id BIGINT NOT NULL,
    pin_id BIGINT NOT NULL,
    destination_url VARCHAR(500),
    status ENUM('PENDING_REVIEW', 'APPROVED', 'REJECTED', 'ACTIVE', 'PAUSED') DEFAULT 'PENDING_REVIEW',
    bid_amount DECIMAL(10, 2),
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    saves BIGINT DEFAULT 0,
    total_spent DECIMAL(10, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE,
    INDEX idx_campaign (campaign_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
