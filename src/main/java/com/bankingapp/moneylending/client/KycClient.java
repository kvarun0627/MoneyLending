package com.bankingapp.moneylending.client;

import com.bankingapp.moneylending.dto.KycVerificationRequest;
import com.bankingapp.moneylending.dto.KycVerificationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "kyc-service")
public interface KycClient
{
    @PostMapping("/kyc/verify")
    KycVerificationResponse verifyKyc(@RequestBody KycVerificationRequest request);
}
