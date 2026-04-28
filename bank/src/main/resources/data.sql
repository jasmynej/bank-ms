-- Sample data for testing
INSERT INTO accounts (id, account_number, account_holder_name, pin, balance, created_at, updated_at, active) 
VALUES 
(1, '1234567890', 'John Doe', '1234', 1000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
(2, '0987654321', 'Jane Smith', '5678', 2500.50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
(3, '1111222233', 'Bob Johnson', '9999', 500.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true);

-- Sample transactions
INSERT INTO transactions (id, account_number, type, amount, balance_after, timestamp, description)
VALUES
(1, '1234567890', 'DEPOSIT', 1000.00, 1000.00, CURRENT_TIMESTAMP, 'Initial deposit'),
(2, '0987654321', 'DEPOSIT', 2500.50, 2500.50, CURRENT_TIMESTAMP, 'Initial deposit'),
(3, '1111222233', 'DEPOSIT', 500.00, 500.00, CURRENT_TIMESTAMP, 'Initial deposit');