-- Create transaction schema
CREATE SCHEMA IF NOT EXISTS transaction;

-- Create transaction_type enum
CREATE TYPE transaction.transaction_type AS ENUM ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER');

-- Create transaction_status enum
CREATE TYPE transaction.transaction_status AS ENUM ('COMPLETED', 'FAILED');

-- Create transactions table
CREATE TABLE transaction.transactions (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    type transaction.transaction_type NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    status transaction.transaction_status NOT NULL,
    transfer_group_id UUID,
    timestamp TIMESTAMP NOT NULL
);

-- Create indexes for faster lookups
CREATE INDEX idx_transactions_account_id ON transaction.transactions(account_id);
CREATE INDEX idx_transactions_timestamp ON transaction.transactions(timestamp DESC);
CREATE INDEX idx_transactions_transfer_group_id ON transaction.transactions(transfer_group_id);
