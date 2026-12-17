package com.moneymanager.api;

import com.moneymanager.api.account.AccountEntity;
import com.moneymanager.api.account.AccountRepository;
import com.moneymanager.api.account.AccountService;
import com.moneymanager.api.account.AccountType;
import com.moneymanager.api.account.dto.AccountResponseDTO;
import com.moneymanager.api.transaction.TransactionRepository;
import com.moneymanager.api.transaction.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Balance = opening + income - expense - transfers out + transfers in. */
class AccountBalanceTest {

    @Test
    void balancesCombineAllMovements() {
        AccountRepository accounts = mock(AccountRepository.class);
        TransactionRepository txs = mock(TransactionRepository.class);
        when(accounts.findByUserIdOrderByCreatedAtAsc(1L)).thenReturn(List.of(account(10L, "100.00"), account(20L, "0")));
        when(txs.sumByAccountAndType(1L)).thenReturn(List.of(
                typeTotal(10L, TransactionType.INCOME, "500.00"),
                typeTotal(10L, TransactionType.EXPENSE, "120.50"),
                typeTotal(10L, TransactionType.TRANSFER, "200.00")));
        when(txs.sumTransfersIn(1L)).thenReturn(List.of(accountTotal(20L, "200.00")));

        List<AccountResponseDTO> result = new AccountService(accounts, txs).getAll(1L);

        assertEquals(new BigDecimal("279.50"), result.get(0).balance());
        assertEquals(new BigDecimal("200.00"), result.get(1).balance());
    }

    private static AccountEntity account(Long id, String opening) {
        AccountEntity a = new AccountEntity();
        a.setId(id);
        a.setName("A" + id);
        a.setType(AccountType.BANK);
        a.setOpeningBalance(new BigDecimal(opening));
        return a;
    }

    private static TransactionRepository.AccountTypeTotal typeTotal(Long id, TransactionType type, String total) {
        return new TransactionRepository.AccountTypeTotal() {
            public Long getAccountId() { return id; }
            public TransactionType getType() { return type; }
            public BigDecimal getTotal() { return new BigDecimal(total); }
        };
    }

    private static TransactionRepository.AccountTotal accountTotal(Long id, String total) {
        return new TransactionRepository.AccountTotal() {
            public Long getAccountId() { return id; }
            public BigDecimal getTotal() { return new BigDecimal(total); }
        };
    }
}
