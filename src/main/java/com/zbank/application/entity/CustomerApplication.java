package com.zbank.application.entity;

import com.zbank.application.dto.request.CustomerApplicationRequest;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_application")
@NoArgsConstructor
@Setter
@Getter
public class CustomerApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String employerName;
    private String phoneNumber;
    @Column(precision = 15, scale = 2)
    private BigDecimal annualSalary;
    private int existingCreditCards;
    private String identityDocumentName;
    private String identityDocumentNumber;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
