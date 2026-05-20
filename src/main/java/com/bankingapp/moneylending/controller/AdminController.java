package com.bankingapp.moneylending.controller;

import com.bankingapp.moneylending.OverdueLoanScheduler;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@AllArgsConstructor
public class AdminController {

    private final OverdueLoanScheduler scheduler;

    // manually trigger the job for testing
    @PostMapping("/trigger-overdue-job")
    public ResponseEntity<String> triggerOverdueJob()
    {
        scheduler.markOverdueLoans();
        return ResponseEntity.ok("Overdue job triggered!");
    }
}
