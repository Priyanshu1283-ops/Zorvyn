package com.zorvyn.project.dto.response;

import com.zorvyn.project.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        BigDecimal amount,
        TransactionType type,
        String category,
        LocalDate date,
        String notes,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
