package com.authsystem.backend.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(

                Long id,

                String name,

                String description,

                String category,

                BigDecimal price,

                Integer quantity,

                Instant createdAt,

                Instant updatedAt

) {
}