package com.example.pharmacyservice.models.dto.event;

import java.time.Instant;

public record OrderEvent(
        String orderId,
        Long medicineId,
        Integer quantity,
        Instant timestamp
) {
}
