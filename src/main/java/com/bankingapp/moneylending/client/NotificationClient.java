package com.bankingapp.moneylending.client;

import com.bankingapp.moneylending.dto.NotificationEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient
{
    @PostMapping("/notifications")
    ResponseEntity<Void> sendNotification(
            @RequestBody NotificationEvent event
    );
}
