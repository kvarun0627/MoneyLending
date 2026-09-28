package com.bankingapp.moneylending.repository;

import com.bankingapp.moneylending.entity.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RepaymentRepository extends JpaRepository<Repayment, UUID> { }
