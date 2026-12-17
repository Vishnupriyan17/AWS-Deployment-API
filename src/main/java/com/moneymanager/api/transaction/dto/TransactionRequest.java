package com.moneymanager.api.transaction.dto;

import com.moneymanager.api.transaction.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull TransactionType type,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 13, fraction = 2) BigDecimal amount,
        @NotNull LocalDate date,
        @NotNull Long accountId,
        Long toAccountId,
        Long categoryId,
        @Size(max = 255) String note) {
}
