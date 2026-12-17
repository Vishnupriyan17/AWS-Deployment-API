package com.moneymanager.api.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long>,
        JpaSpecificationExecutor<TransactionEntity> {

    Optional<TransactionEntity> findByIdAndUserId(Long id, Long userId);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByAccountIdOrToAccountId(Long accountId, Long toAccountId);

    List<TransactionEntity> findTop5ByUserIdOrderByDateDescIdDesc(Long userId);

    interface AccountTypeTotal {
        Long getAccountId();
        TransactionType getType();
        BigDecimal getTotal();
    }

    interface AccountTotal {
        Long getAccountId();
        BigDecimal getTotal();
    }

    interface TypeTotal {
        TransactionType getType();
        BigDecimal getTotal();
    }

    interface CategoryTotal {
        Long getCategoryId();
        BigDecimal getTotal();
    }

    interface MonthTypeTotal {
        Number getYear();
        Number getMonth();
        TransactionType getType();
        BigDecimal getTotal();
    }

    @Query("select t.accountId as accountId, t.type as type, sum(t.amount) as total from TransactionEntity t "
            + "where t.userId = :userId group by t.accountId, t.type")
    List<AccountTypeTotal> sumByAccountAndType(Long userId);

    @Query("select t.toAccountId as accountId, sum(t.amount) as total from TransactionEntity t "
            + "where t.userId = :userId and t.type = com.moneymanager.api.transaction.TransactionType.TRANSFER "
            + "group by t.toAccountId")
    List<AccountTotal> sumTransfersIn(Long userId);

    @Query("select t.type as type, sum(t.amount) as total from TransactionEntity t "
            + "where t.userId = :userId and t.date >= :from and t.date < :to group by t.type")
    List<TypeTotal> sumByType(Long userId, LocalDate from, LocalDate to);

    @Query("select t.categoryId as categoryId, sum(t.amount) as total from TransactionEntity t "
            + "where t.userId = :userId and t.type = com.moneymanager.api.transaction.TransactionType.EXPENSE "
            + "and t.date >= :from and t.date < :to group by t.categoryId order by sum(t.amount) desc")
    List<CategoryTotal> sumExpenseByCategory(Long userId, LocalDate from, LocalDate to);

    @Query("select extract(year from t.date) as year, extract(month from t.date) as month, t.type as type, "
            + "sum(t.amount) as total from TransactionEntity t "
            + "where t.userId = :userId and t.date >= :from and t.date < :to "
            + "group by extract(year from t.date), extract(month from t.date), t.type")
    List<MonthTypeTotal> sumByMonthAndType(Long userId, LocalDate from, LocalDate to);
}
