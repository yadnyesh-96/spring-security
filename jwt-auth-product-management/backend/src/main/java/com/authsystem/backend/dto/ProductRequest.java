package com.authsystem.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(

    @NotBlank(message = "Product name is required")
    @Size(
        max = 100,
        message = "Product name cannot exceed 100 characters"
    )
    String name,

    @Size(
        max = 100,
        message = "Description cannot exceed 1000 characters"
    )
    String description,

    @NotBlank(message = "Category is required")
    @Size(
        max = 50,
        message = "Category cannot exceed 50 characters"
    )
    String category,

    @NotNull(message = "Price is required")
    @DecimalMin(
        value = "0.01",
        message = "Price must be greater than zero"
    )
    @Digits(
        integer = 10,
        fraction = 2,
        message = "Price must contain at most 10 integer and 2 decimal digits"
    )
    BigDecimal price,

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(
        message = "Quantity cannot be negative"
    )
    Integer quantity
) {}
