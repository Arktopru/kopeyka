package ru.arktopru.kopeyka.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Проводка журнала. Append-only: ни сервис, ни репозиторий не предусматривают
 * обновление или удаление — ошибку исправляют контр-проводкой.
 */
@Entity
@Table(name = "ledger_entry")
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    /** Сумма в минорных единицах валюты счёта (копейки для RUB). Ноль запрещён на уровне БД. */
    @Column(nullable = false)
    private long amount;

    /** Идентификатор внешней транзакции: откуда проводка взялась. */
    @Column(name = "txn_id", nullable = false)
    private String txnId;

    @Column(nullable = false)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LedgerEntry() {
    }

    public LedgerEntry(Account account, long amount, String txnId, String description, Instant createdAt) {
        this.account = account;
        this.amount = amount;
        this.txnId = txnId;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public long getAmount() {
        return amount;
    }

    public String getTxnId() {
        return txnId;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
