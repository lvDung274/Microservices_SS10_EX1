package com.example.pharmacyservice.models.dto.req;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PriceReq(
        @NotNull(message = "Price must be not empty")
        @Positive(message = "Price must be greater than 0")
        BigDecimal price
) {
}
