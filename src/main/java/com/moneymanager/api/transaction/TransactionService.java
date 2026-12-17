package com.moneymanager.api.transaction;

import com.moneymanager.api.account.AccountEntity;
import com.moneymanager.api.account.AccountRepository;
import com.moneymanager.api.account.AccountService;
import com.moneymanager.api.account.dto.AccountResponseDTO;
import com.moneymanager.api.category.CategoryEntity;
import com.moneymanager.api.category.CategoryRepository;
import com.moneymanager.api.category.CategoryService;
import com.moneymanager.api.category.CategoryType;
import com.moneymanager.api.exception.ApiException;
import com.moneymanager.api.transaction.dto.PageDTO;
import com.moneymanager.api.transaction.dto.SummaryResponseDTO;
import com.moneymanager.api.transaction.dto.TransactionRequest;
import com.moneymanager.api.transaction.dto.TransactionResponseDTO;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private static final int TREND_MONTHS = 6;

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService,
                              AccountRepository accountRepository, CategoryService categoryService,
                              CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
        this.categoryService = categoryService;
        this.categoryRepository = categoryRepository;
    }

    public PageDTO<TransactionResponseDTO> search(Long userId, LocalDate from, LocalDate to, TransactionType type,
                                                  Long accountId, Long categoryId, String q, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw ApiException.badRequest("from must not be after to");
        }
        Specification<TransactionEntity> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("userId"), userId));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.get("date"), from));
            if (to != null) p.add(cb.lessThanOrEqualTo(root.get("date"), to));
            if (type != null) p.add(cb.equal(root.get("type"), type));
            if (accountId != null) {
                p.add(cb.or(cb.equal(root.get("accountId"), accountId), cb.equal(root.get("toAccountId"), accountId)));
            }
            if (categoryId != null) p.add(cb.equal(root.get("categoryId"), categoryId));
            if (q != null && !q.isBlank()) {
                p.add(cb.like(cb.lower(root.get("note")), "%" + q.trim().toLowerCase() + "%"));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Order.desc("date"), Sort.Order.desc("id")));
        Page<TransactionEntity> result = transactionRepository.findAll(spec, pageRequest);
        return new PageDTO<>(toResponses(userId, result.getContent()), result.getTotalElements(),
                result.getNumber(), result.getSize());
    }

    public TransactionResponseDTO create(Long userId, TransactionRequest request) {
        TransactionEntity tx = new TransactionEntity();
        tx.setUserId(userId);
        apply(tx, userId, request);
        return toResponses(userId, List.of(transactionRepository.save(tx))).get(0);
    }

    public TransactionResponseDTO update(Long id, Long userId, TransactionRequest request) {
        TransactionEntity tx = getOwned(id, userId);
        apply(tx, userId, request);
        return toResponses(userId, List.of(transactionRepository.save(tx))).get(0);
    }

    public void delete(Long id, Long userId) {
        transactionRepository.delete(getOwned(id, userId));
    }

    public SummaryResponseDTO summary(Long userId, int year, int month) {
        if (month < 1 || month > 12 || year < 1900 || year > 9999) {
            throw ApiException.badRequest("Invalid year or month");
        }
        YearMonth selected = YearMonth.of(year, month);
        LocalDate from = selected.atDay(1);
        LocalDate to = selected.plusMonths(1).atDay(1);

        BigDecimal totalBalance = accountService.getAll(userId).stream()
                .map(AccountResponseDTO::balance).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<TransactionType, BigDecimal> byType = new HashMap<>();
        transactionRepository.sumByType(userId, from, to).forEach(r -> byType.put(r.getType(), r.getTotal()));
        BigDecimal income = byType.getOrDefault(TransactionType.INCOME, BigDecimal.ZERO);
        BigDecimal expense = byType.getOrDefault(TransactionType.EXPENSE, BigDecimal.ZERO);

        Map<Long, CategoryEntity> categories = categoryMap(userId);
        List<SummaryResponseDTO.CategorySlice> slices = transactionRepository.sumExpenseByCategory(userId, from, to)
                .stream().map(r -> {
                    CategoryEntity c = categories.get(r.getCategoryId());
                    return new SummaryResponseDTO.CategorySlice(r.getCategoryId(),
                            c != null ? c.getName() : "Uncategorised", c != null ? c.getColor() : null, r.getTotal());
                }).toList();

        return new SummaryResponseDTO(totalBalance, income, expense, income.subtract(expense), slices,
                trend(userId, selected), toResponses(userId, transactionRepository.findTop5ByUserIdOrderByDateDescIdDesc(userId)));
    }

    /** Income and expense for the selected month and the months before it, oldest first, gaps filled with zero. */
    private List<SummaryResponseDTO.MonthPoint> trend(Long userId, YearMonth selected) {
        YearMonth first = selected.minusMonths(TREND_MONTHS - 1L);
        Map<YearMonth, Map<TransactionType, BigDecimal>> totals = new HashMap<>();
        transactionRepository.sumByMonthAndType(userId, first.atDay(1), selected.plusMonths(1).atDay(1))
                .forEach(r -> totals.computeIfAbsent(YearMonth.of(r.getYear().intValue(), r.getMonth().intValue()),
                        k -> new HashMap<>()).put(r.getType(), r.getTotal()));
        List<SummaryResponseDTO.MonthPoint> points = new ArrayList<>();
        for (YearMonth m = first; !m.isAfter(selected); m = m.plusMonths(1)) {
            Map<TransactionType, BigDecimal> t = totals.getOrDefault(m, Map.of());
            points.add(new SummaryResponseDTO.MonthPoint(m.toString(),
                    t.getOrDefault(TransactionType.INCOME, BigDecimal.ZERO),
                    t.getOrDefault(TransactionType.EXPENSE, BigDecimal.ZERO)));
        }
        return points;
    }

    private TransactionEntity getOwned(Long id, Long userId) {
        return transactionRepository.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Transaction"));
    }

    /** Checks the request against the transaction type and that every referenced row belongs to the user. */
    private void apply(TransactionEntity tx, Long userId, TransactionRequest request) {
        accountService.getOwned(request.accountId(), userId);
        if (request.type() == TransactionType.TRANSFER) {
            if (request.toAccountId() == null) {
                throw ApiException.badRequest("toAccountId is required for a transfer");
            }
            if (request.toAccountId().equals(request.accountId())) {
                throw ApiException.badRequest("Cannot transfer to the same account");
            }
            accountService.getOwned(request.toAccountId(), userId);
            tx.setToAccountId(request.toAccountId());
            tx.setCategoryId(null);
        } else {
            if (request.categoryId() == null) {
                throw ApiException.badRequest("categoryId is required for income and expense");
            }
            CategoryEntity category = categoryService.getOwned(request.categoryId(), userId);
            CategoryType expected = request.type() == TransactionType.INCOME ? CategoryType.INCOME : CategoryType.EXPENSE;
            if (category.getType() != expected) {
                throw ApiException.badRequest("Category " + category.getName() + " is not an " + expected.name().toLowerCase() + " category");
            }
            tx.setCategoryId(category.getId());
            tx.setToAccountId(null);
        }
        tx.setType(request.type());
        tx.setAmount(request.amount());
        tx.setDate(request.date());
        tx.setAccountId(request.accountId());
        tx.setNote(request.note() != null && !request.note().isBlank() ? request.note().trim() : null);
    }

    // ponytail: loads all of the user's accounts/categories to name rows; fine for personal-scale data.
    private List<TransactionResponseDTO> toResponses(Long userId, List<TransactionEntity> txs) {
        Map<Long, AccountEntity> accounts = accountRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .collect(Collectors.toMap(AccountEntity::getId, Function.identity()));
        Map<Long, CategoryEntity> categories = categoryMap(userId);
        return txs.stream().map(t -> {
            AccountEntity from = accounts.get(t.getAccountId());
            AccountEntity to = t.getToAccountId() != null ? accounts.get(t.getToAccountId()) : null;
            CategoryEntity c = t.getCategoryId() != null ? categories.get(t.getCategoryId()) : null;
            return new TransactionResponseDTO(t.getId(), t.getType(), t.getAmount(), t.getDate(),
                    t.getAccountId(), from != null ? from.getName() : null,
                    t.getToAccountId(), to != null ? to.getName() : null,
                    t.getCategoryId(), c != null ? c.getName() : null, c != null ? c.getColor() : null,
                    t.getNote());
        }).toList();
    }

    private Map<Long, CategoryEntity> categoryMap(Long userId) {
        return categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId).stream()
                .collect(Collectors.toMap(CategoryEntity::getId, Function.identity()));
    }
}
