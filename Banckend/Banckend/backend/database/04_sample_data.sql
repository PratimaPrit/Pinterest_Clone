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
 'https://images.unsplash.com/photo-1505959990342-2e21b1f79c0b?w=600&auto=format&fit=crop&q=60',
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
