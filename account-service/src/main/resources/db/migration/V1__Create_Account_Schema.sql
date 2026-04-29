-- Create account schema
CREATE SCHEMA IF NOT EXISTS account;

-- Create account_type enum
CREATE TYPE account.account_type AS ENUM ('CHECKING', 'SAVINGS');

-- Create accounts table
CREATE TABLE account.accounts (
    id UUID PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    user_id UUID NOT NULL,
    account_type account.account_type NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT balance_non_negative CHECK (balance >= 0)
);

-- Create indexes for faster lookups
CREATE INDEX idx_accounts_user_id ON account.accounts(user_id);
CREATE INDEX idx_accounts_account_number ON account.accounts(account_number);
