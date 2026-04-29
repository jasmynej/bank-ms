-- Create notification schema
CREATE SCHEMA IF NOT EXISTS notification;

-- Create notification_type enum
CREATE TYPE notification.notification_type AS ENUM ('TRANSACTION_ALERT');

-- Create notifications table
CREATE TABLE notification.notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    account_id UUID NOT NULL,
    transaction_id UUID NOT NULL,
    message TEXT NOT NULL,
    notification_type notification.notification_type NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Create indexes for faster lookups
CREATE INDEX idx_notifications_user_id ON notification.notifications(user_id);
CREATE INDEX idx_notifications_created_at ON notification.notifications(created_at DESC);
CREATE INDEX idx_notifications_transaction_id ON notification.notifications(transaction_id);
