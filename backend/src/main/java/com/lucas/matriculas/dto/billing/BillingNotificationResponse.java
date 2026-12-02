package com.lucas.matriculas.dto.billing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.lucas.matriculas.enums.BillingNotificationType;

public record BillingNotificationResponse(
        String id,
        String semesterId,
        BillingNotificationType type,
        List<Item> items,
        BigDecimal totalAmount,
        Instant sentAt) {

    public record Item(String subjectCode, String subjectName, int credits, BigDecimal price) {
    }
}
