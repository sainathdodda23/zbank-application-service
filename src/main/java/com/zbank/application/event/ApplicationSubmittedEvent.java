package com.zbank.application.event;

import java.math.BigDecimal;

public record ApplicationSubmittedEvent(
        Long eventId,
        Long applicationId,
        BigDecimal annualSalary,
        int existingCreditCards
) {}
