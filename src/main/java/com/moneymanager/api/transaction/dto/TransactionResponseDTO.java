package com.moneymanager.api.transaction.dto;

import com.moneymanager.api.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponseDTO(
        Long id,
        TransactionType type,
        BigDecimal amount,
        LocalDate date,
        Long accountId,
        String accountName,
        Long toAccountId,
        String toAccountName,
        Long categoryId,
        String categoryName,
        String categoryColor,
        String note) {
}
