package com.bankingapp.moneylending.exception;

public class NotificationServiceUnavailableException extends RuntimeException
{
    public NotificationServiceUnavailableException() {
        super("Notification service is currently unavailable");
    }

    public NotificationServiceUnavailableException(Throwable cause) {
        super("Notification service is currently unavailable", cause);
    }
}
