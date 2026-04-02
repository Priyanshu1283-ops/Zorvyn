package com.zorvyn.project.dto.request;

import com.zorvyn.project.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull TransactionType type,
        @NotBlank String category,
        @NotNull @PastOrPresent LocalDate date,
        String notes
) {}
