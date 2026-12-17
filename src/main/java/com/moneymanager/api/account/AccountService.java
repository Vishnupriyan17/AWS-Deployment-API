package com.moneymanager.api.account;

import com.moneymanager.api.account.dto.AccountRequest;
import com.moneymanager.api.account.dto.AccountResponseDTO;
import com.moneymanager.api.exception.ApiException;
import com.moneymanager.api.transaction.TransactionRepository;
import com.moneymanager.api.transaction.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<AccountResponseDTO> getAll(Long userId) {
        Map<Long, BigDecimal> movements = netMovements(userId);
        return accountRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(a -> toResponse(a, movements.getOrDefault(a.getId(), BigDecimal.ZERO)))
                .toList();
    }

    public AccountEntity getOwned(Long id, Long userId) {
        return accountRepository.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Account"));
    }

    public AccountResponseDTO create(Long userId, AccountRequest request) {
        AccountEntity account = new AccountEntity();
        account.setUserId(userId);
        apply(account, request);
        return toResponse(accountRepository.save(account), BigDecimal.ZERO);
    }

    public AccountResponseDTO update(Long id, Long userId, AccountRequest request) {
        AccountEntity account = getOwned(id, userId);
        apply(account, request);
        return toResponse(accountRepository.save(account), netMovements(userId).getOrDefault(id, BigDecimal.ZERO));
    }

    public void delete(Long id, Long userId) {
        AccountEntity account = getOwned(id, userId);
        if (transactionRepository.existsByAccountIdOrToAccountId(id, id)) {
            throw ApiException.badRequest("Cannot delete an account that has transactions");
        }
        accountRepository.delete(account);
    }

    /**
     * How much each account's balance moved away from its opening balance:
     * income adds, expense and outgoing transfers subtract, incoming transfers add.
     */
    Map<Long, BigDecimal> netMovements(Long userId) {
        Map<Long, BigDecimal> result = new HashMap<>();
        for (TransactionRepository.AccountTypeTotal row : transactionRepository.sumByAccountAndType(userId)) {
            BigDecimal signed = row.getType() == TransactionType.INCOME ? row.getTotal() : row.getTotal().negate();
            result.merge(row.getAccountId(), signed, BigDecimal::add);
        }
        for (TransactionRepository.AccountTotal row : transactionRepository.sumTransfersIn(userId)) {
            result.merge(row.getAccountId(), row.getTotal(), BigDecimal::add);
        }
        return result;
    }

    private void apply(AccountEntity account, AccountRequest request) {
        account.setName(request.name().trim());
        account.setType(request.type());
        account.setOpeningBalance(request.openingBalance() != null ? request.openingBalance() : BigDecimal.ZERO);
    }

    private AccountResponseDTO toResponse(AccountEntity a, BigDecimal movement) {
        return new AccountResponseDTO(a.getId(), a.getName(), a.getType(), a.getOpeningBalance(),
                a.getOpeningBalance().add(movement));
    }
}
