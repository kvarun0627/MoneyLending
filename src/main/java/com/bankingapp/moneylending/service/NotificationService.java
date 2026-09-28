package com.bankingapp.moneylending.service;

import com.bankingapp.moneylending.client.NotificationClient;
import com.bankingapp.moneylending.dto.NotificationEvent;
import com.bankingapp.moneylending.exception.NotificationServiceUnavailableException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationClient notificationClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public NotificationService(
            NotificationClient notificationClient,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory
    ) {
        this.notificationClient = notificationClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    @Async
    public void publishLoanApproved(UUID customerId,
                                    String customerName,
                                    String email,
                                    BigDecimal principal) {
        NotificationEvent event = new NotificationEvent(
                "LOAN_APPROVED",
                customerId,
                customerName,
                email,
                "Your loan of ₹" + principal + " has been approved!",
                LocalDateTime.now()
        );

        sendNotification(event);
        log.info("📤 Published LOAN_APPROVED event for: {}", email);
    }

    @Async
    public void publishLoanOverdue(UUID customerId,
                                   String customerName,
                                   String email,
                                   BigDecimal principal) {
        NotificationEvent event = new NotificationEvent(
                "LOAN_OVERDUE",
                customerId,
                customerName,
                email,
                "Your loan of ₹" + principal + " is overdue!",
                LocalDateTime.now()
        );

        sendNotification(event);
        log.info("📤 Published LOAN_OVERDUE event for: {}", email);
    }

    @Async
    public void publishKycVerified(UUID customerId,
                                   String customerName,
                                   String email) {
        NotificationEvent event = new NotificationEvent(
                "KYC_VERIFIED",
                customerId,
                customerName,
                email,
                "Your KYC has been verified successfully!",
                LocalDateTime.now()
        );
        sendNotification(event);
        log.info("📤 Published KYC_VERIFIED event for: {}", email);
    }

    private ResponseEntity<Void> handleNotificationServiceFailure(
            Throwable throwable
    )
    {
        if (throwable instanceof RetryableException ||
                throwable instanceof CallNotPermittedException) {

            throw new NotificationServiceUnavailableException(throwable);
        }

        if (throwable instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }

        throw new NotificationServiceUnavailableException(throwable);
    }

    public void sendNotification(NotificationEvent notificationEvent)
    {
        circuitBreakerFactory.create("notificationService").run(
                () -> notificationClient.sendNotification(notificationEvent),
                this::handleNotificationServiceFailure
        );
    }

}
