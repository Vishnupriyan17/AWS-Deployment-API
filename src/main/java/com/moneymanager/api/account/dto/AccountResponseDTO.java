package com.moneymanager.api.account.dto;

import com.moneymanager.api.account.AccountType;

import java.math.BigDecimal;

public record AccountResponseDTO(Long id, String name, AccountType type, BigDecimal openingBalance, BigDecimal balance) {
}
