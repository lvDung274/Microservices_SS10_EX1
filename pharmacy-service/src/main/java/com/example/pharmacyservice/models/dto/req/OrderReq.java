package com.example.pharmacyservice.models.dto.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderReq(
        @NotNull(message = "MedicineId must be not empty")
        Long medicineId,

        @NotNull(message = "Quantity must be not empty")
        @Min(value = 1, message = "Quantity must be greater than 0")
        Integer quantity
) {
}
