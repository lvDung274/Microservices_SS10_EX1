package com.example.pharmacyservice.models.dto.req;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record MedicineReq(
        @NotBlank(message = "Name must be not empty")
        String name,

        @NotNull(message = "Quantity must be not empty")
        @Min(value = 0, message = "Quantity must not be negative")
        Integer quantity,

        @NotNull(message = "Price must be not empty")
        @Positive(message = "Price must be greater than 0")
        BigDecimal price
) {
}
