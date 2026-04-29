package com.bankingapp.moneylending.repository;

import com.bankingapp.moneylending.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AccountRepository   extends JpaRepository<Account, UUID> {}
