package com.bankingapp.moneylending.repository;

import com.bankingapp.moneylending.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerRepository  extends JpaRepository<Customer, UUID> {}
