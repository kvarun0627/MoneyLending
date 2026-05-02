package com.bankingapp.moneylending.entity;

import com.bankingapp.moneylending.enums.CustomerPriority;
import com.bankingapp.moneylending.enums.KycStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    private String name;

    @Email
    @NotBlank
    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus = KycStatus.PENDING;

    @Enumerated(EnumType.STRING)
    private CustomerPriority priority = CustomerPriority.STANDARD;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;


    @Version
    private Long version;

    @PreUpdate
    public void onUpdate() { this.updatedAt = LocalDateTime.now(); }
}
