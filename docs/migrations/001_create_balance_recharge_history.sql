-- Create balance_recharge_history table
CREATE TABLE balance_recharge_history (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    card_number VARCHAR(255),
    card_holder_name VARCHAR(255),
    expiry_date VARCHAR(10),
    cvv VARCHAR(4),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Create index for better performance
CREATE INDEX idx_balance_recharge_history_user_id ON balance_recharge_history(user_id);
CREATE INDEX idx_balance_recharge_history_created_at ON balance_recharge_history(created_at);