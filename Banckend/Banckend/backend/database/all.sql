-- Pinterest Backend Database Schema
-- User Service Database: pinterest_users

DROP DATABASE IF EXISTS pinterest_users;
CREATE DATABASE pinterest_users;
USE pinterest_users;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    profile_image_url VARCHAR(500),
    bio VARCHAR(500),
    location VARCHAR(255),
    website VARCHAR(255),
    mobile_number VARCHAR(20),
    is_business_account BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    role ENUM('USER', 'BUSINESS', 'ADMIN') DEFAULT 'USER',
    followers_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    pins_count INT DEFAULT 0,
    boards_count INT DEFAULT 0,
    failed_login_attempts INT DEFAULT 0,
    locked_until TIMESTAMP NULL,
    last_login_at TIMESTAMP NULL,
    password_reset_token VARCHAR(255),
    password_reset_token_expiry TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;



-- Invalidated tokens table
CREATE TABLE IF NOT EXISTS invalidated_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(500) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    invalidated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    INDEX idx_token (token(255)),
    INDEX idx_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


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


-- Pinterest Backend Database Schema
-- Collaboration Service Database: pinterest_collaboration

DROP DATABASE IF EXISTS pinterest_collaboration;
CREATE DATABASE pinterest_collaboration;
USE pinterest_collaboration;

-- User follows table (Migrated from user-service)
-- Note: No FK to users table as it resides in pinterest_users database
CREATE TABLE IF NOT EXISTS user_follows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    follower_id BIGINT NOT NULL,
    following_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_follow (follower_id, following_id),
    INDEX idx_follower (follower_id),
    INDEX idx_following (following_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Invitations table (Migrated from user-service)
CREATE TABLE IF NOT EXISTS invitations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    type ENUM('CONNECTION', 'BOARD_COLLABORATION') NOT NULL,
    board_id BIGINT,
    message VARCHAR(500),
    status ENUM('PENDING', 'ACCEPTED', 'DECLINED', 'IGNORED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP NULL,
    INDEX idx_sender (sender_id),
    INDEX idx_receiver_status (receiver_id, status),
    INDEX idx_board (board_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Board Collaborators table (New)
CREATE TABLE IF NOT EXISTS board_collaborators (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    board_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role ENUM('OWNER', 'EDITOR', 'VIEWER') DEFAULT 'VIEWER',
    added_by_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_collaboration (board_id, user_id),
    INDEX idx_board (board_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Blocks table (New)
CREATE TABLE IF NOT EXISTS user_blocks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blocker_id BIGINT NOT NULL,
    blocked_user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_block (blocker_id, blocked_user_id),
    INDEX idx_blocker (blocker_id),
    INDEX idx_blocked (blocked_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Reports table (New)
CREATE TABLE IF NOT EXISTS user_reports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    reported_user_id BIGINT NOT NULL,
    reason ENUM('SPAM', 'HARASSMENT', 'INAPPROPRIATE_CONTENT', 'IMPERSONATION', 'INTELLECTUAL_PROPERTY', 'OTHER') NOT NULL,
    description VARCHAR(1000),
    status ENUM('PENDING', 'REVIEWING', 'RESOLVED', 'DISMISSED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    resolved_by_id BIGINT,
    INDEX idx_reporter (reporter_id),
    INDEX idx_reported (reported_user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Sample Data Loader for Pinterest Backend
-- Run after schema creation

-- Use User Service Database
USE pinterest_users;

-- Insert sample users
INSERT INTO users (username, email, password, full_name, bio, is_business_account, role) VALUES
('john_doe', 'john@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3Yq7aqaA7.rB1DfpHhui', 'John Doe', 'Pinterest enthusiast and designer', FALSE, 'USER'),
('jane_smith', 'jane@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3Yq7aqaA7.rB1DfpHhui', 'Jane Smith', 'DIY lover and home decorator', FALSE, 'USER'),
('business_user', 'business@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3Yq7aqaA7.rB1DfpHhui', 'Business Account', 'Official business account', TRUE, 'BUSINESS'),
('admin_user', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3Yq7aqaA7.rB1DfpHhui', 'Admin User', 'System administrator', FALSE, 'ADMIN');

-- Password for all users: password123

-- Password for all users: password123

-- Use Collaboration Service Database
USE pinterest_collaboration;

-- Insert sample follows (Migrated to separate DB)
INSERT INTO user_follows (follower_id, following_id) VALUES
(1, 2), (1, 3), (2, 1), (2, 3), (3, 1);

-- Use Content Service Database
USE pinterest_content;

-- Insert sample boards
INSERT INTO boards (user_id, name, description, is_private, display_order) VALUES
(1, 'Home Decor Ideas', 'Beautiful home decoration inspiration', FALSE, 0),
(1, 'Travel Destinations', 'Places I want to visit', FALSE, 1),
(1, 'Private Board', 'My private collection', TRUE, 2),
(2, 'DIY Projects', 'Fun DIY crafts and projects', FALSE, 0),
(2, 'Recipe Collection', 'Delicious recipes to try', FALSE, 1),
(3, 'Product Showcase', 'Our featured products', FALSE, 0);

-- Insert sample pins
-- Insert sample pins with real Unsplash images
INSERT INTO pins (user_id, board_id, title, description, image_url, is_draft, is_sponsored) VALUES
-- Home Decor Board (User 1)
(1, 1, 'Modern Living Room',
 'Contemporary living room design with minimalist approach',
 'https://tse1.mm.bing.net/th/id/OIP.qkD9L5DJ462op4izzgRmPwHaEo?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

(1, 1, 'Cozy Bedroom Setup',
 'Warm and inviting bedroom decoration ideas',
 'https://tse2.mm.bing.net/th/id/OIP.BD9cf1eaFBIVQLMXThVtLgHaE6?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

-- Travel Board (User 1)
(1, 2, 'Urban Travel Vibes',
 'Exploring beautiful city architecture while traveling',
 'https://tse1.mm.bing.net/th/id/OIP._SvPOTOk_JxRIHhGJFpKdwHaE8?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

(1, 2, 'Night City Lights',
 'Stunning city view captured at night',
 'https://th.bing.com/th/id/OIP.iEr3wYNFd6TQkLVeLquy4gHaEK?o=7&cb=defcachec2rm=3&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

-- DIY Projects Board (User 2)
(2, 4, 'DIY Workspace Setup',
 'Creative DIY workspace inspiration',
 'https://tse1.mm.bing.net/th/id/OIP.FAqLtQqnls5UDVX1_Wt2XgHaEo?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

(2, 4, 'Handmade Craft Ideas',
 'Beautiful handmade crafts for home decoration',
 'https://tse2.mm.bing.net/th/id/OIP._pMhftMXohqP8wqSpjcmAwHaFj?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

-- Recipe / Lifestyle Board (User 2)
(2, 5, 'Minimal Kitchen Design',
 'Clean and minimal kitchen inspiration',
 'data:image/webp;base64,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',
 FALSE, FALSE),

(2, 5, 'Modern Dining Setup',
 'Elegant dining space design',
 'https://tse2.mm.bing.net/th/id/OIP.VDiy0S4LiSx2gjB09P_EdAHaEK?cb=defcachec2&rs=1&pid=ImgDetMain&o=7&rm=3',
 FALSE, FALSE),

-- Business Product Showcase (User 3)
(3, 6, 'Premium Lifestyle Product',
 'Showcasing premium lifestyle products',
 'https://tse4.mm.bing.net/th/id/OIP._Eb7pJQvd2T0N1y1DjuF7QHaEK?cb=defcachec2&pid=ImgDet&w=172&h=97&c=7&dpr=1.1&o=7&rm=3',
 FALSE, TRUE),

(3, 6, 'Luxury Product Display',
 'Elegant and premium product presentation',
 'https://images.unsplash.com/photo-1514282401047-d79a71a590e8?w=600&auto=format&fit=crop&q=60',
 FALSE, TRUE);
-- INSERT INTO pins (user_id, board_id, title, description, image_url, is_draft, is_sponsored) VALUES
-- (1, 1, 'Modern Living Room', 'Contemporary living room design with minimalist approach', 'https://example.com/images/living-room.jpg', FALSE, FALSE),
-- (1, 1, 'Cozy Bedroom Setup', 'Warm and inviting bedroom decoration ideas', 'https://example.com/images/bedroom.jpg', FALSE, FALSE),
-- (1, 2, 'Paris at Night', 'Beautiful Eiffel Tower illuminated at night', 'https://example.com/images/paris.jpg', FALSE, FALSE),
-- (2, 4, 'DIY Candle Making', 'Step by step guide to make your own candles', 'https://example.com/images/candles.jpg', FALSE, FALSE),
-- (2, 5, 'Chocolate Cake Recipe', 'Delicious homemade chocolate cake', 'https://example.com/images/cake.jpg', FALSE, FALSE),
-- (3, 6, 'Premium Product', 'Check out our latest premium product', 'https://example.com/images/product.jpg', FALSE, TRUE);

-- Insert pin keywords
INSERT INTO pin_keywords (pin_id, keyword) VALUES
(1, 'living room'), (1, 'modern'), (1, 'decor'),
(2, 'bedroom'), (2, 'cozy'), (2, 'interior'),
(3, 'paris'), (3, 'travel'), (3, 'france'),
(4, 'diy'), (4, 'candles'), (4, 'crafts'),
(5, 'recipe'), (5, 'chocolate'), (5, 'baking'),
(6, 'product'), (6, 'sponsored');

-- Insert search suggestions
INSERT INTO search_suggestions (term, search_count) VALUES
('home decor', 1500),
('diy projects', 1200),
('travel', 1000),
('recipes', 950),
('fashion', 900),
('photography', 850),
('art', 800),
('fitness', 750),
('gardening', 700),
('technology', 650);

-- Use Business Service Database
USE pinterest_business;

-- Insert sample business profile
INSERT INTO business_profiles (user_id, business_name, business_type, description, website_url, contact_email, is_verified) VALUES
(3, 'Sample Business', 'E-commerce', 'We sell amazing products online', 'https://samplebusiness.com', 'contact@samplebusiness.com', TRUE);

-- Insert sample campaign
INSERT INTO campaigns (business_profile_id, name, description, status, objective, budget, daily_budget, start_date, end_date) VALUES
(1, 'Summer Sale Campaign', 'Promoting our summer collection', 'ACTIVE', 'TRAFFIC', 1000.00, 50.00, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY));

-- Insert sample sponsored pin
INSERT INTO sponsored_pins (campaign_id, pin_id, destination_url, status, bid_amount) VALUES
(1, 6, 'https://samplebusiness.com/summer-sale', 'ACTIVE', 0.50);
