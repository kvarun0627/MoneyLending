package com.bankingapp.moneylending.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Async
    public void sendOverdueNotification(String customerName, String email, BigDecimal principal)
    {
        try
        {
            // simulate notification sending delay
            Thread.sleep(500);

            // in real world → Twilio SMS / SendGrid email
            log.info("📧 Notification sent to {} ({}) — " + "Loan of ₹{} is OVERDUE!", customerName, email, principal);

        } catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            log.error("Notification interrupted for {}", email);
        }
    }
}
