package com.moneymanager.api.transaction;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "transaction", indexes = @Index(columnList = "userId, date"))
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate date;

    /** Account the money comes from (expense, transfer) or goes into (income). */
    @Column(nullable = false)
    private Long accountId;

    /** Only for transfers. */
    private Long toAccountId;

    /** Only for income and expense. */
    private Long categoryId;

    @Column(length = 255)
    private String note;

    private Instant createdAt = Instant.now();
}
