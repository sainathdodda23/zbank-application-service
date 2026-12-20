package com.zbank.application.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CustomerApplicationRequest(
        @NotBlank(message="First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email Id is required")
        @Email(message = "Invalid email format")
        String email,

        @NotNull(message="Annual salary is required")
        @DecimalMin(value="0.01",message = "Salary must be greater than zero")
        BigDecimal annualSalary,

        @Min(value = 0,message = "Existing credit cards cannot be negative")
        int existingCreditCards,

        @NotBlank(message = "Document name is required")
        String identityDocumentName,

        @NotBlank(message = "Document number is required")
        String identityDocumentNumber,

        @NotBlank(message = "Employer name is required")
        String employerName
) {

}
