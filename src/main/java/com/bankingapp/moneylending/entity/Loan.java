package com.bankingapp.moneylending.entity;

import com.bankingapp.moneylending.enums.InterestType;
import com.bankingapp.moneylending.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
public class Loan
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(precision = 19, scale = 4)
    private BigDecimal principal;

    private Double interestRate;

    @Enumerated(EnumType.STRING)
    private InterestType interestType;

    @Column(precision = 19, scale = 4)
    private BigDecimal amountPaid =  BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private LoanStatus status = LoanStatus.PENDING;

    private LocalDate dueDate;

    @Version
    private Long version;
}
