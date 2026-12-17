package com.moneymanager.api.account.dto;

import com.moneymanager.api.account.AccountType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull AccountType type,
        // May be negative, e.g. a credit card that already has a balance owing.
        @Digits(integer = 13, fraction = 2) BigDecimal openingBalance) {
}
