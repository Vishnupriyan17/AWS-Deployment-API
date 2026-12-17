package com.moneymanager.api.transaction.dto;

import java.math.BigDecimal;
import java.util.List;

public record SummaryResponseDTO(
        BigDecimal totalBalance,
        BigDecimal monthIncome,
        BigDecimal monthExpense,
        BigDecimal monthNet,
        List<CategorySlice> expenseByCategory,
        List<MonthPoint> trend,
        List<TransactionResponseDTO> recent) {

    public record CategorySlice(Long categoryId, String name, String color, BigDecimal amount) {
    }

    /** month is "yyyy-MM". */
    public record MonthPoint(String month, BigDecimal income, BigDecimal expense) {
    }
}
