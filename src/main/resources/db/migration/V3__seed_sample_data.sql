MERGE INTO users (id, email, full_name, active, created_at, updated_at)
KEY (id)
VALUES
('11111111-1111-1111-1111-111111111111', 'buyer@example.com', 'Sample Buyer', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('22222222-2222-2222-2222-222222222222', 'seller@example.com', 'Sample Seller', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
