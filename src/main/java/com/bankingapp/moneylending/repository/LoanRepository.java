package com.bankingapp.moneylending.repository;

import com.bankingapp.moneylending.entity.Account;
import com.bankingapp.moneylending.entity.Loan;
import com.bankingapp.moneylending.enums.LoanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRepository extends JpaRepository<Loan, UUID>
{
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Loan l WHERE l.id = :loanId")
    Optional<Loan> findByIdWithLock(@Param("loanId") UUID loanId);

    // finds all active loans past their due date
    @Query("SELECT l FROM Loan l WHERE l.dueDate < :today " + "AND l.status = :status")
    List<Loan> findOverdueLoans(@Param("today") LocalDate today, @Param("status") LoanStatus status);
}
