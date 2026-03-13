-- Pinterest Backend Database Schema
-- Content Service Database: pinterest_content
DROP DATABASE IF EXISTS pinterest_content;
CREATE DATABASE pinterest_content;
USE pinterest_content;

-- Boards table
CREATE TABLE IF NOT EXISTS boards (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    cover_image_url VARCHAR(500),
    is_private BOOLEAN DEFAULT FALSE,
    is_collaborative BOOLEAN DEFAULT FALSE,
    display_order INT DEFAULT 0,
    pins_count INT DEFAULT 0,
    followers_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_user_order (user_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Pins table
CREATE TABLE IF NOT EXISTS pins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    board_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    video_url VARCHAR(500),
    source_url VARCHAR(500),
    alt_text VARCHAR(255),
    attribution VARCHAR(255),
    is_draft BOOLEAN DEFAULT FALSE,
    is_sponsored BOOLEAN DEFAULT FALSE,
    is_private BOOLEAN DEFAULT FALSE,
    likes_count INT DEFAULT 0,
    saves_count INT DEFAULT 0,
    comments_count INT DEFAULT 0,
    views_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_board_id (board_id),
    INDEX idx_created_at (created_at),
    INDEX idx_is_private (is_private),
    FULLTEXT INDEX idx_search (title, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Pin keywords table
CREATE TABLE IF NOT EXISTS pin_keywords (
    pin_id BIGINT NOT NULL,
    keyword VARCHAR(100) NOT NULL,
    FOREIGN KEY (pin_id) REFERENCES pins(id) ON DELETE CASCADE,
    INDEX idx_keyword (keyword)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Search suggestions table (for search service)
CREATE TABLE IF NOT EXISTS search_suggestions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    term VARCHAR(255) NOT NULL UNIQUE,
    search_count BIGINT DEFAULT 0,
    last_searched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_term (term),
    INDEX idx_search_count (search_count DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



-- Pin Reports table
CREATE TABLE IF NOT EXISTS pin_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporting_user_id BIGINT NOT NULL,
    pin_id BIGINT NOT NULL,
    reason ENUM('SPAM','INAPPROPRIATE_CONTENT','COPYRIGHT_ISSUE','HARASSMENT','OTHER') NOT NULL,
    comments VARCHAR(300),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_pin_reports_user_id (reporting_user_id),
    INDEX idx_pin_reports_pin_id (pin_id),
    INDEX idx_pin_reports_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


