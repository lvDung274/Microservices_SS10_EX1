package com.example.pharmacyservice.models.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NotificationReq(
        @NotBlank(message = "Email must be not empty")
        @Email(message = "Email is not valid")
        String email
) {
}
