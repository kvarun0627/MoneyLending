package com.bankingapp.moneylending;

import com.bankingapp.moneylending.entity.Customer;
import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.enums.LoanStatus;
import com.bankingapp.moneylending.repository.LoanRepository;
import com.bankingapp.moneylending.service.NotificationService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@AllArgsConstructor
public class OverdueLoanScheduler
{

    private static final Logger log = LoggerFactory.getLogger(OverdueLoanScheduler.class);

    private final LoanRepository loanRepository;
    private final NotificationService notificationService;


    // runs every day at 2 AM
    // cron = "second minute hour day month weekday"
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void markOverdueLoans() {
        log.info("🕐 Overdue loan job started at {}", LocalDateTime.now());

        List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now(), LoanStatus.ACTIVE);

        if (overdueLoans.isEmpty()) {
            log.info("✅ No overdue loans found");
            return;
        }

        log.info("⚠️ Found {} overdue loans", overdueLoans.size());

        for (Loan loan : overdueLoans) {
            // mark overdue
            loan.setStatus(LoanStatus.OVERDUE);
            loanRepository.save(loan);
            Customer customer = loan.getCustomer();
            // fire notification in background — doesn't wait!
            notificationService.publishLoanOverdue(
                    customer.getId(),
                    customer.getName(),
                    customer.getEmail(),
                    loan.getPrincipal()
            );

            log.info("Marked loan {} as OVERDUE", loan.getId());
        }

        log.info("✅ Overdue loan job completed. " +
                "Processed {} loans", overdueLoans.size());
    }
}
